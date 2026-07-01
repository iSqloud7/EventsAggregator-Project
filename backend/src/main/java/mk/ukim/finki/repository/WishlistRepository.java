package mk.ukim.finki.repository;

import mk.ukim.finki.model.entities.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    List<Wishlist> findByUser(User user);
    Optional<Wishlist> findByUserAndEvent(User user, Event event);
    boolean existsByUserAndEvent(User user, Event event);
    void deleteByEventId(Long eventId);
    Optional<Wishlist> findByUserAndTheaterShow(User user, TheaterShow theaterShow);
    boolean existsByUserAndTheaterShow(User user, TheaterShow theaterShow);
    void deleteByTheaterShowId(Long theater_show_id);
    Optional<Wishlist> findByUserAndMovie(User user, Movie movie);
    boolean existsByUserAndMovie(User user, Movie movie);
    void deleteByMovieId(Long movie_id);
    long countByUserUsername (String username);
}