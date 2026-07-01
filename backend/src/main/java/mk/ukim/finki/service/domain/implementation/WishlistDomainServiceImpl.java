package mk.ukim.finki.service.domain.implementation;

import mk.ukim.finki.model.entities.*;
import mk.ukim.finki.model.exceptions.*;
import mk.ukim.finki.repository.*;
import mk.ukim.finki.service.domain.WishlistDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class WishlistDomainServiceImpl implements WishlistDomainService {

    private final WishlistRepository wishlistRepository;
    private final EventRepository eventRepository;
    private final TheaterShowRepository theaterShowRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public WishlistDomainServiceImpl(WishlistRepository wishlistRepository,
                                     EventRepository eventRepository,
                                     TheaterShowRepository theaterShowRepository,
                                     MovieRepository movieRepository,
                                     UserRepository userRepository) {
        this.wishlistRepository = wishlistRepository;
        this.eventRepository = eventRepository;
        this.theaterShowRepository = theaterShowRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Optional<Wishlist> addToWishlist(Long userId, Long itemId, String type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);

        if ("THEATER".equalsIgnoreCase(type)) {
            TheaterShow theaterShow = theaterShowRepository.findById(itemId)
                    .orElseThrow(() -> new TheaterShowNotFoundException(itemId));

            if (wishlistRepository.existsByUserAndTheaterShow(user, theaterShow)) {
                throw new WishlistAlreadyExistsException();
            }
            wishlist.setTheaterShow(theaterShow);
            wishlist.setEvent(null);
            wishlist.setMovie(null);

        } else if ("MOVIE".equalsIgnoreCase(type)) {
            Movie movie = movieRepository.findById(itemId)
                    .orElseThrow(() -> new MovieNotFoundException(itemId));

            if (wishlistRepository.existsByUserAndMovie(user, movie)) {
                throw new WishlistAlreadyExistsException();
            }
            wishlist.setMovie(movie);
            wishlist.setEvent(null);
            wishlist.setTheaterShow(null);

        } else {
            Event event = eventRepository.findById(itemId)
                    .orElseThrow(() -> new EventNotFoundException(itemId));

            if (wishlistRepository.existsByUserAndEvent(user, event)) {
                throw new WishlistAlreadyExistsException();
            }
            wishlist.setEvent(event);
            wishlist.setTheaterShow(null);
            wishlist.setMovie(null);
        }

        return Optional.of(wishlistRepository.save(wishlist));
    }

    @Override
    @Transactional
    public void removeFromWishlist(Long userId, Long itemId, String type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if ("THEATER".equalsIgnoreCase(type)) {
            theaterShowRepository.findById(itemId).ifPresent(theaterShow ->
                    wishlistRepository.findByUserAndTheaterShow(user, theaterShow)
                            .ifPresent(wishlistRepository::delete)
            );

        } else if ("MOVIE".equalsIgnoreCase(type)) {
            movieRepository.findById(itemId).ifPresent(movie ->
                    wishlistRepository.findByUserAndMovie(user, movie)
                            .ifPresent(wishlistRepository::delete)
            );

        } else {
            eventRepository.findById(itemId).ifPresent(event ->
                    wishlistRepository.findByUserAndEvent(user, event)
                            .ifPresent(wishlistRepository::delete)
            );
        }
    }

    @Override
    public List<Wishlist> findByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        return wishlistRepository.findByUser(user);
    }

    @Override
    public boolean isInWishlist(Long userId, Long itemId, String type) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return false;

        if ("THEATER".equalsIgnoreCase(type)) {
            TheaterShow theaterShow = theaterShowRepository.findById(itemId).orElse(null);
            return theaterShow != null && wishlistRepository.existsByUserAndTheaterShow(user, theaterShow);

        } else if ("MOVIE".equalsIgnoreCase(type)) {
            Movie movie = movieRepository.findById(itemId).orElse(null);
            return movie != null && wishlistRepository.existsByUserAndMovie(user, movie);

        } else {
            Event event = eventRepository.findById(itemId).orElse(null);
            return event != null && wishlistRepository.existsByUserAndEvent(user, event);
        }
    }
}