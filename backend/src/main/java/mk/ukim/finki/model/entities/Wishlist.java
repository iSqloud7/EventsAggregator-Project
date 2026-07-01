package mk.ukim.finki.model.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "WISHLISTS")
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "event_id",nullable = true)
    private Event event;

    @ManyToOne
    @JoinColumn(name = "theater_show_id", nullable = true)
    private TheaterShow theaterShow;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = true)
    private Movie movie;

    public Wishlist() {}

    public Wishlist(User user, Event event) {
        this.user = user;
        this.event = event;
        this.theaterShow = null;
    }

    public Wishlist(User user, TheaterShow theaterShow) {
        this.user = user;
        this.theaterShow = theaterShow;
        this.event = null;
    }

    public Wishlist(User user, Movie movie) {
        this.user = user;
        this.movie = movie;
        this.event = null;
    }

    public Wishlist(User user, Event event, TheaterShow theaterShow) {
        this.user = user;
        this.event = event;
        this.theaterShow = theaterShow;
    }

    public Wishlist(User user, Event event, Movie movie) {
        this.user = user;
        this.event = event;
        this.movie = movie;
    }

    public Wishlist(Long id, User user, Event event, TheaterShow theaterShow) {
        this.id = id;
        this.user = user;
        this.event = event;
        this.theaterShow = theaterShow;
    }

    public Wishlist(Long id, User user, Event event, Movie movie) {
        this.id = id;
        this.user = user;
        this.event = event;
        this.movie = movie;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public TheaterShow getTheaterShow() {
        return theaterShow;
    }

    public void setTheaterShow(TheaterShow theaterShow) {
        this.theaterShow = theaterShow;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }
}