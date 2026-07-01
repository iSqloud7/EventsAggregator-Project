package mk.ukim.finki.service.application;

import mk.ukim.finki.model.dtos.movie_dto.DisplayMovieDTO;
import mk.ukim.finki.model.dtos.movie_dto.CreateMovieDTO;
import mk.ukim.finki.model.dtos.theater_show_dto.DisplayTheaterShowDTO;

import java.util.List;
import java.util.Optional;

public interface MovieApplicationService {

    Optional<DisplayMovieDTO> create(CreateMovieDTO createMovieDTO);

    Optional<DisplayMovieDTO> update(Long id, CreateMovieDTO createMovieDTO);

    void delete(Long id);

    List<DisplayMovieDTO> findAll();

    Optional<DisplayMovieDTO> findById(Long id);

    List<DisplayMovieDTO> findByCity(String city);

    List<DisplayMovieDTO> findByDate(String dateStart);

    List<DisplayMovieDTO> searchByTitle(String keyword);

    List<DisplayMovieDTO> filter(String city, String dateStart, String keyword);

}
