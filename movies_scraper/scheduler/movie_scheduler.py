import schedule
import time
import sys
from pathlib import Path

# Add project root to path so all modules are accessible.
ROOT_DIR = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT_DIR))

# Add db_postgres_manager to path for relative imports.
CONNECTOR_DIR = ROOT_DIR / "db_postgres_manager"
sys.path.insert(0, str(CONNECTOR_DIR))

from movies_scraper.scrapers.scraper_movie import run_cineplexx_scraper
from services.movie_service import load_movies_from_json

def cineplexx_job():
    print("Starting scraping job...")

    movies = run_cineplexx_scraper()

    if movies:
        load_movies_from_json(movies)
        print(f"Inserted {len(movies)} movies into database!")
    else:
        print("No movies scraped!")

cineplexx_job()

# schedule.every(24).hours.do(cineplexx_job)
# print("Cineplexx Scheduler is successfully running...")

# while True:
#     schedule.run_pending()
#     time.sleep(60)

