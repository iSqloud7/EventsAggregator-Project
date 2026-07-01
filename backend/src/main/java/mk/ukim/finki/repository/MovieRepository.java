package mk.ukim.finki.repository;

import mk.ukim.finki.model.entities.Movie;
import mk.ukim.finki.model.entities.TheaterShow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByCity(String city);

    List<Movie> findByDateStart(String dateStart);

    List<TheaterShow> findByCityAndDateStart(String city, String dateStart);

    List<Movie> findByGenreContainingIgnoreCase(String genre);


    @Query("""
                SELECT DISTINCT movie FROM  Movie movie
                WHERE LOWER(movie.title) LIKE  LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Movie> searchByTitle(@Param("keyword") String keyword);

    @Query("""
                SELECT DISTINCT movie FROM Movie movie
                WHERE (:city IS NULL OR movie.city = :city)
                AND (:dateStart IS NULL OR movie.dateStart = :dateStart)
                AND (:keyword IS NULL OR LOWER(movie.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    List<Movie> filterMovie(
            @Param("city") String city,
            @Param("dateStart") String dateStart,
            @Param("keyword") String keyword
    );
}
