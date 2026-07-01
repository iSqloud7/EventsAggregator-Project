package mk.ukim.finki.model.dtos.movie_dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import mk.ukim.finki.model.entities.Movie;

import java.util.List;
import java.util.stream.Collectors;

public record DisplayMovieDTO(
        Long id,
        String title,
        String image,
        String location,
        String price,
        @JsonProperty("time_start")
        String timeStart,
        String dateStart,
        String city,
        String description,
        String genre,
        String duration,
        @JsonProperty("next_show_date")
        String nextShowDate
) {
    public static DisplayMovieDTO from(Movie movie) {
        return new DisplayMovieDTO(
                movie.getId(),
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

    public static List<DisplayMovieDTO> from(List<Movie> movies) {
        return movies.stream().map(DisplayMovieDTO::from).collect(Collectors.toList());
    }

}