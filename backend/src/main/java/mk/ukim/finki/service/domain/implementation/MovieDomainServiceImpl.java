package mk.ukim.finki.service.domain.implementation;

import jakarta.transaction.Transactional;
import mk.ukim.finki.model.entities.Movie;
import mk.ukim.finki.model.entities.TheaterShow;
import mk.ukim.finki.repository.MovieRepository;
import mk.ukim.finki.repository.WishlistRepository;
import mk.ukim.finki.service.domain.MovieDomainService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieDomainServiceImpl implements MovieDomainService {

    private final MovieRepository movieRepository;
    private final WishlistRepository wishlistRepository;

    public MovieDomainServiceImpl(MovieRepository movieRepository, WishlistRepository wishlistRepository) {
        this.movieRepository = movieRepository;
        this.wishlistRepository = wishlistRepository;
    }

    @Override
    public Optional<Movie> create(Movie movie) {
        return Optional.of(this.movieRepository.save(movie));
    }

    @Override
    public Optional<Movie> update(Long id, Movie movie) {
        Optional<Movie> movieObj = this.movieRepository.findById(id);

        if (movieObj.isPresent()) {
            Movie existingMovie = movieObj.get();
            existingMovie.setTitle(movie.getTitle());
            existingMovie.setImage(movie.getImage());
            existingMovie.setLocation(movie.getLocation());
            existingMovie.setPrice(movie.getPrice());
            existingMovie.setTimeStart(movie.getTimeStart());
            existingMovie.setDateStart(movie.getDateStart());
            existingMovie.setCity(movie.getCity());
            existingMovie.setDescription(movie.getDescription());

            return Optional.of(this.movieRepository.save(existingMovie));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        wishlistRepository.deleteByMovieId(id);
        this.movieRepository.deleteById(id);
    }

    @Override
    public List<Movie> findAll() {
        return this.movieRepository.findAll();
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return this.movieRepository.findById(id);
    }

    @Override
    public List<Movie> findByCity(String city) {
        return this.movieRepository.findAll().stream()
                .filter(s -> s.getCity() != null && s.getCity().equalsIgnoreCase(city))
                .toList();
    }

    @Override
    public List<Movie> findByDate(String dateStart) {
        return this.movieRepository.findAll().stream()
                .filter(s -> s.getDateStart() != null && s.getDateStart().equals(dateStart))
                .toList();
    }

    @Override
    public List<Movie> searchByTitle(String keyword) {
        return this.movieRepository.findAll().stream()
                .filter(s -> s.getTitle() != null && s.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .toList();
    }

    @Override
    public List<Movie> filter(String city, String dateStart, String keyword) {
        return this.movieRepository.filterMovie(city, dateStart, keyword);
    }
}
