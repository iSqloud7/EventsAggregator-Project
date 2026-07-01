package mk.ukim.finki.model.entities;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "MOVIES")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title")
    private String title;

    @Column(name = "image")
    private String image;

    @Column(name = "location")
    private String location;

    @Column(name = "price")
    private String price;

    @Column(name = "time_start")
    private String timeStart;

    @Column(name = "date_start")
    private String dateStart;

    @Column(name = "city")
    private String city;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "genre")
    private String genre;

    @Column(name = "duration")
    private String duration;

    @Column(name = "next_show_date")
    private String nextShowDate;


    public Movie() {}

    public Movie(String title, String image, String location, String price,
                 String timeStart, String dateStart, String city, String description,
                 String genre, String duration, String nextShowDate) {
        this.title = title;
        this.image = image;
        this.location = location;
        this.price = price;
        this.timeStart = timeStart;
        this.dateStart = dateStart;
        this.city = city;
        this.description = description;
        this.genre = genre;
        this.duration = duration;
        this.nextShowDate = nextShowDate;
    }

    public Movie(Long id, String title, String image, String location,
                 String price, String timeStart, String dateStart, String city,
                 String description, String genre, String duration, String nextShowDate) {
        this.id = id;
        this.title = title;
        this.image = image;
        this.location = location;
        this.price = price;
        this.timeStart = timeStart;
        this.dateStart = dateStart;
        this.city = city;
        this.description = description;
        this.genre = genre;
        this.duration = duration;
        this.nextShowDate = nextShowDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getTimeStart() {
        return timeStart;
    }

    public void setTimeStart(String timeStart) {
        this.timeStart = timeStart;
    }

    public String getDateStart() {
        return dateStart;
    }

    public void setDateStart(String dateStart) {
        this.dateStart = dateStart;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getNextShowDate() {
        return nextShowDate;
    }

    public void setNextShowDate(String nextShowDate) {
        this.nextShowDate = nextShowDate;
    }
}