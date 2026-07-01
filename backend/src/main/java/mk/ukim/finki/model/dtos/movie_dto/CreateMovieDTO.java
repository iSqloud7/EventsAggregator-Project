package mk.ukim.finki.model.dtos.movie_dto;

import mk.ukim.finki.model.entities.Movie;
import java.util.List;
import java.util.stream.Collectors;

public record CreateMovieDTO(
        String title,
        String image,
        String location,
        String price,
        String timeStart,
        String dateStart,
        String city,
        String description,
        String genre,
        String duration,
        String nextShowDate
) {
    public static CreateMovieDTO from(Movie movie) {
        return new CreateMovieDTO(
                movie.getTitle(),
                movie.getImage(),
                movie.getLocation(),
                movie.getPrice(),
                movie.getTimeStart(),
                movie.getDateStart(),
                movie.getCity(),
                movie.getDescription(),
                movie.getGenre(),
                movie.getDuration(),
                movie.getNextShowDate()
        );
    }

    public static List<CreateMovieDTO> from(List<Movie> movies) {
        return movies.stream().map(CreateMovieDTO::from).collect(Collectors.toList());
    }

    public Movie toMovie() {
        return new Movie(title, image, location, price, timeStart,
                dateStart, city, description, genre, duration, nextShowDate);
    }
}