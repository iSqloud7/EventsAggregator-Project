import re
import json
from datetime import date, datetime
from playwright.sync_api import sync_playwright

BASE_URL = "https://www.cineplexx.mk"

TABS = {
    "top": "/film?category=top&location=all&date=all",
    "now": "/film?category=now&location=all&date=all",
    "upcoming": "/film?category=upcoming&date=all",
}

MK_MONTHS = {
    "јануари": 1, "февруари": 2, "март": 3, "април": 4,
    "мај": 5, "јуни": 6, "јули": 7, "август": 8,
    "септември": 9, "октомври": 10, "ноември": 11, "декември": 12,
}

DEFAULT_PRICE = "350,00 ДЕН"
REGULAR_TICKET_KEYWORDS = ["регуларна", "redovna", "стандард", "standard", "adult", "возрасн", "normal"]

def clean_text(text):
    if not text:
        return None
    text = text.replace("\xa0", " ").replace("\n", " ").replace("\r", " ")
    return re.sub(r"\s+", " ", text).strip()

def extract_price_only(raw_price):
    if not raw_price:
        return raw_price

    cleaned = clean_text(raw_price)
    if not cleaned:
        return raw_price

    match = (
        re.search(r"(\d{1,3}(?:[.,]\d{2})?\s*ДЕН)\s*$", cleaned, re.IGNORECASE)
        or re.search(r"(\d{1,3}(?:[.,]\d{2})?\s*ДЕН)", cleaned, re.IGNORECASE)
    )
    return match.group(1).strip() if match else cleaned

def parse_mk_dropdown_date(label):
    if not label:
        return None
    label_stripped = label.strip()
    label_lower = label_stripped.lower()

    if label_lower == "денес":
        return date.today().strftime("%d.%m.%Y")

    if re.match(r"^\d{4}$", label_lower):
        return None

    match = re.match(r"(\d+)\.\s*(\w+)", label_stripped, re.IGNORECASE)
    if match:
        day = int(match.group(1))
        month_name = match.group(2).lower()
        month_num = MK_MONTHS.get(month_name)
        if month_num:
            year = date.today().year
            if month_num < date.today().month:
                year += 1
            return f"{day:02d}.{month_num:02d}.{year}"

    return None

def extract_movie_cards(page):
    cards = page.query_selector_all("ul.l-entity li.l-entity__item")
    results = []

    for card in cards:
        link_el = card.query_selector("a.l-entity__item-link")
        img_el = card.query_selector("img.b-image-with-loader__img")
        title_el = card.query_selector("figcaption.l-entity__figure-caption")
        date_el = card.query_selector("figcaption.l-entity__figure-caption_startDate")

        if not link_el:
            continue

        href = link_el.get_attribute("href")
        if not href or "/film/" not in href:
            continue

        full_link = BASE_URL + href if href.startswith("/") else href
        title = clean_text(title_el.inner_text()) if title_el else None

        image_url = None
        if img_el:
            image_url = (
                img_el.get_attribute("src")
                or img_el.get_attribute("data-src")
                or img_el.get_attribute("data-lazy-src")
            )

        date_start = None
        if date_el:
            raw_date = clean_text(date_el.inner_text())
            m = re.search(r"(\d{2}\.\d{2}\.\d{4})", raw_date or "")
            if m:
                date_start = m.group(1)

        results.append({
            "title": title,
            "image_url": image_url,
            "link": full_link,
            "date_start": date_start,
        })

    return results

def get_next_show_date_from_dropdown(page):
    option_selector = "ul.sc-hEsumM li.sc-ktHwxA span.l-options__item-label"

    def read_options():
        return [
            clean_text(el.inner_text())
            for el in page.query_selector_all(option_selector)
            if clean_text(el.inner_text())
        ]

    labels = read_options()

    if not labels:
        try:
            dp = page.query_selector("div.cinema-details__datepicker")
            if dp:
                dp.click()
                page.wait_for_timeout(600)
        except Exception:
            pass
        labels = read_options()

    today = date.today()
    for label in labels:
        if "денес" in label.lower():
            return today.strftime("%d.%m.%Y")

    for label in labels:
        parsed = parse_mk_dropdown_date(label)
        if parsed:
            try:
                d = datetime.strptime(parsed, "%d.%m.%Y").date()
                if d >= today:
                    return parsed
            except ValueError:
                continue

    return None

def extract_movie_details(page, url):
    today_str = date.today().strftime("%Y-%m-%d")
    separator = "&" if "?" in url else "?"
    dated_url = f"{url}{separator}date={today_str}"

    try:
        page.goto(dated_url, wait_until="networkidle", timeout=20000)
    except Exception as e:
        print(f"Error navigating to {dated_url}: {e}")
        return None

    description = ""
    desc_container = page.query_selector("div.b-movie-description")
    if desc_container:
        try:
            btn = page.query_selector("button.b-movie-description__btn")
            if btn:
                btn.click()
                page.wait_for_timeout(400)
        except Exception:
            pass

        paragraphs = desc_container.query_selector_all("p")
        desc_texts = [clean_text(p.inner_text()) for p in paragraphs]
        description = "\n\n".join([t for t in desc_texts if t])

    genre = None
    genre_el = page.query_selector("p.b-title-with-poster__genre")
    if genre_el:
        genre = clean_text(genre_el.inner_text())

    duration = None
    for dur_el in page.query_selector_all("p.b-title-with-poster__duration"):
        txt = clean_text(dur_el.inner_text())
        if txt and re.search(r"\d+\s*h(?:\s*\d+\s*m)?|\d+\s*min", txt):
            duration = txt

    info = {}
    for row in page.query_selector_all("div.b-entity-info__row"):
        key_el = row.query_selector("strong")
        value_el = row.query_selector("span")
        if key_el and value_el:
            k = clean_text(key_el.inner_text())
            v = clean_text(value_el.inner_text())
            if k:
                info[k] = v

    cinema_name = None
    cinema_el = page.query_selector("a.b-entity-content__title")
    if cinema_el:
        cinema_name = clean_text(cinema_el.inner_text())

    showtimes = []
    for ticket in page.query_selector_all("li.l-tickets__item"):
        time_el = ticket.query_selector("p.l-tickets__item-time")
        hall_el = ticket.query_selector("p.l-tickets__item-cinema")
        tech_el = ticket.query_selector("p.l-tickets__item-info")
        link_el = ticket.query_selector("a.l-tickets__item-link")
        session_href = link_el.get_attribute("href") if link_el else None
        showtimes.append({
            "time": clean_text(time_el.inner_text()) if time_el else None,
            "hall": clean_text(hall_el.inner_text()) if hall_el else None,
            "technology": clean_text(tech_el.inner_text()) if tech_el else None,
            "session_url": (BASE_URL + session_href) if session_href and session_href.startswith("/") else session_href,
        })

    next_show_date = get_next_show_date_from_dropdown(page)
    if not next_show_date:
        next_show_date = date.today().strftime("%d.%m.%Y")

    return {
        "description": description,
        "genre": genre,
        "duration": duration,
        "info": info,
        "cinema_name": cinema_name,
        "showtimes": showtimes,
        "time_start": showtimes[0]["time"] if showtimes else None,
        "next_show_date": next_show_date,
    }


def find_regular_ticket_button(page):
    plus_buttons = page.query_selector_all("button:has(svg.svg-plus)")
    if not plus_buttons:
        return None

    fallback_btn = plus_buttons[0]

    for btn in plus_buttons:
        label_text = None
        try:
            handle = btn.evaluate_handle(
                """
                el => {
                    let node = el;
                    for (let i = 0; i < 8 && node; i++) {
                        node = node.parentElement;
                        if (!node) break;
                        const text = (node.innerText || '').trim();
                        if (text.length > 1) return node;
                    }
                    return null;
                }
                """
            )
            row_el = handle.as_element()
            if row_el:
                label_text = clean_text(row_el.inner_text())
        except Exception as e:
            print(f"[ticket-label] Error reading label: {e}")

        if label_text and any(k in label_text.lower() for k in REGULAR_TICKET_KEYWORDS):
            return btn

    return fallback_btn

def select_first_free_seat_and_read_total(page, debug_name):
    try:
        page.wait_for_selector("li.l-seats__item[tabindex='0']", timeout=8000)
    except Exception as e:
        print(f"[{debug_name}] Seats did not load in time: {e}")

    candidates = page.query_selector_all("li.l-seats__item[tabindex='0']")
    print(f"[{debug_name}] Found {len(candidates)} seat candidates")

    free_seat = None
    for c in candidates:
        img = c.query_selector("img")
        src = img.get_attribute("src") if img else ""
        if src and "free.svg" in src:
            free_seat = c
            break
    if not free_seat and candidates:
        free_seat = candidates[0]

    if not free_seat:
        with open(f"/tmp/{debug_name}_seats_step.html", "w", encoding="utf-8") as f:
            f.write(page.content())
        print(f"[{debug_name}] No free seat found")
        return None

    try:
        free_seat.click()
        page.wait_for_timeout(1000)
    except Exception as e:
        print(f"[{debug_name}] Error clicking seat: {e}")
        return None

    page.screenshot(path=f"/tmp/{debug_name}_after_seat_click.png", full_page=True)

    price = None
    try:
        price_locator = page.locator(r"text=/\d{1,3}([.,]\d{2})?\s*ДЕН/").first
        price_locator.wait_for(state="visible", timeout=6000)
        price = clean_text(price_locator.inner_text())
    except Exception as e:
        print(f"[{debug_name}] Regex locator could not find price: {e}")

    if not price:
        total_el = page.query_selector("div.sc-ipZHIp strong")
        if total_el:
            price = clean_text(total_el.inner_text())

    if not price:
        price = next(
            (
                txt for txt in (
                    clean_text(el.inner_text()) for el in page.query_selector_all("span, strong, p")
                )
                if txt and "ДЕН" in txt
            ),
            None,
        )

    if not price:
        with open(f"/tmp/{debug_name}_after_seat_click.html", "w", encoding="utf-8") as f:
            f.write(page.content())
        print(f"[{debug_name}] No price found on the page")
        return None

    clean_price = extract_price_only(price)
    print(f"[{debug_name}] SUCCESS: price = {clean_price}")
    return clean_price


def extract_ticket_price(page, showtimes, debug_name="debug"):
    session_url = next((st["session_url"] for st in showtimes if st.get("session_url")), None)

    if not session_url:
        print(f"[{debug_name}] No session_url -> DEFAULT_PRICE")
        return DEFAULT_PRICE

    print(f"[{debug_name}] Opening: {session_url}")
    try:
        page.goto(session_url, wait_until="networkidle", timeout=20000)
    except Exception as e:
        print(f"[{debug_name}] Error during goto: {e}")
        return DEFAULT_PRICE

    page.screenshot(path=f"/tmp/{debug_name}_tickets_step.png", full_page=True)

    plus_button = find_regular_ticket_button(page)
    if not plus_button:
        with open(f"/tmp/{debug_name}_tickets_step.html", "w", encoding="utf-8") as f:
            f.write(page.content())
        print(f"[{debug_name}] '+' button not found -> HTML saved")
        return DEFAULT_PRICE

    try:
        plus_button.click()
        page.wait_for_timeout(600)
    except Exception as e:
        print(f"[{debug_name}] Error clicking plus button: {e}")
        return DEFAULT_PRICE

    next_btn = page.get_by_text("Следно", exact=True).first
    if not next_btn or next_btn.count() == 0:
        print(f"[{debug_name}] 'Next' button not found")
        return DEFAULT_PRICE

    if next_btn.get_attribute("disabled") is not None:
        print(f"[{debug_name}] 'Next' button is still disabled after clicking plus")
        return DEFAULT_PRICE

    try:
        next_btn.click()
        page.wait_for_timeout(1500)
    except Exception as e:
        print(f"[{debug_name}] Error clicking 'Next': {e}")
        return DEFAULT_PRICE

    price = select_first_free_seat_and_read_total(page, debug_name)
    return price if price else DEFAULT_PRICE


def run_cineplexx_scraper():
    all_movies = {}
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True)
        page = browser.new_page()

        for tab_name, tab_path in TABS.items():
            url = BASE_URL + tab_path
            try:
                page.goto(url, wait_until="networkidle", timeout=20000)
            except Exception as e:
                print(f"Error fetching tab {tab_name}: {e}")
                continue

            page.wait_for_timeout(1500)
            cards = extract_movie_cards(page)

            for card in cards:
                full_link = card["link"]
                if full_link in all_movies:
                    all_movies[full_link]["categories"].add(tab_name)
                    continue

                details = extract_movie_details(page, full_link)
                final_date = details["next_show_date"] if details and details["next_show_date"] else card.get("date_start")

                price = DEFAULT_PRICE
                if details and details.get("showtimes"):
                    slug = full_link.rstrip("/").split("/")[-1].split("?")[0]

                    price = extract_ticket_price(page, details["showtimes"], debug_name=slug)
                    if price == DEFAULT_PRICE:
                        print(f"[{slug}] First attempt failed -> trying once more...")
                        page.wait_for_timeout(1000)
                        price = extract_ticket_price(page, details["showtimes"], debug_name=f"{slug}_retry")

                movie_entry = {
                    "title": card["title"],
                    "image_url": card["image_url"],
                    "link": full_link,
                    "date_start": card["date_start"],
                    "next_show_date": final_date,
                    "time_start": details["time_start"] if details else None,
                    "price": price,
                    "city": "Скопје",
                    "categories": {tab_name},
                    "description": details["description"] if details else "",
                    "genre": details["genre"] if details else None,
                    "duration": details["duration"] if details else None,
                    "info": details["info"] if details else {},
                    "cinema_name": details["cinema_name"] if details else None,
                    "showtimes": details["showtimes"] if details else [],
                }
                all_movies[full_link] = movie_entry
        browser.close()

    result = []
    for movie in all_movies.values():
        movie["categories"] = list(movie["categories"])
        result.append(movie)
    return result


if __name__ == "__main__":
    movies = run_cineplexx_scraper()
    print(f"Scraped {len(movies)} movies")
    print(json.dumps(movies, indent=2, ensure_ascii=False))