from db.database import Session
from db.models import Movie

def load_movies_from_json(movies: list):
    session = Session()
    try:
        for m in movies:
            existing = session.query(Movie).filter_by(title=m["title"]).first()
            if existing:
                existing.image       = m.get("image_url")
                existing.location    = m.get("location")
                existing.price       = m.get("price")
                existing.time_start  = m.get("time_start")
                existing.date_start  = m.get("date_start")
                existing.city        = m.get("city")
                existing.description = m.get("description")
                existing.genre       = m.get("genre")
                existing.duration    = m.get("duration")
                existing.next_show_date = m.get("next_show_date")

            else:
                movie = Movie(
                    title       = m["title"],
                    image       = m.get("image_url"),
                    location    = m.get("location"),
                    price       = m.get("price", "350 ден."),
                    time_start  = m.get("time_start"),
                    date_start  = m.get("date_start"),
                    city        = m.get("city"),
                    description = m.get("description"),
                    genre       = m.get("genre"),
                    duration    = m.get("duration"),
                    next_show_date  = m.get("next_show_date"),
                )
                session.add(movie)
        session.commit()
        print(f"Movies synced. {len(movies)} movies processed.")
    except Exception as e:
        session.rollback()
        print(f"Database error during sync: {e}")
    finally:
        session.close()




