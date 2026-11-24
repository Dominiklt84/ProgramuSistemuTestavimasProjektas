package lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.service;

import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.dto.OmdbMovieResponse;
import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.factory.OmdbMovieFactory;
import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.model.Movie;
import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testų klasė, tikrinanti MovieService veikimą.
 */
@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private OmdbService omdbService;

    @Mock
    private OmdbMovieFactory omdbMovieFactory;

    @Mock
    private MovieViewService movieViewService;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getAllMoviesReturnsRepositoryMovies() {
        Movie movie = movie("Inception", 1L);
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        assertEquals(List.of(movie), movieService.getAllMovies());

        verify(movieRepository).findAll();
    }

    @Test
    void getMovieByIdRegistersViewWhenMovieExists() {
        Movie movie = movie("Inception", 1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        Optional<Movie> result = movieService.getMovieById(1L);

        assertTrue(result.isPresent());
        assertEquals(movie, result.get());

        verify(movieViewService).registerView(movie);
    }

    @Test
    void getMovieByIdDoesNotRegisterViewWhenMovieMissing() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Movie> result = movieService.getMovieById(99L);

        assertTrue(result.isEmpty());

        verifyNoInteractions(movieViewService);
    }

    @Test
    void saveMovieDelegatesToRepository() {
        Movie movie = movie("Matrix", null);
        Movie saved = movie("Matrix", 5L);

        when(movieRepository.save(movie)).thenReturn(saved);

        assertEquals(saved, movieService.saveMovie(movie));
    }

    @Test
    void deleteMovieDeletesMovie() {
        Movie movie = movie("Test", 7L);

        when(movieRepository.findById(7L))
                .thenReturn(Optional.of(movie));

        movieService.deleteMovie(7L);

        verify(movieRepository).delete(movie);
    }

    @Test
    void deleteMovieThrowsWhenMovieMissing() {
        when(movieRepository.findById(7L))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(RuntimeException.class,
                        () -> movieService.deleteMovie(7L));

        assertEquals("Movie not found", exception.getMessage());
    }

    @Test
    void searchMoviesDelegatesToRepository() {
        Movie movie = movie("Interstellar", 2L);

        when(movieRepository.findByTitleIgnoreCase("interstellar"))
                .thenReturn(List.of(movie));

        assertEquals(
                List.of(movie),
                movieService.searchMovies("interstellar")
        );
    }

    @Test
    void getOrFetchMovieReturnsExistingMovieByRequestedTitle() {
        Movie existing = movie("The Matrix", 1L);

        when(movieRepository.findByTitleIgnoreCase("matrix"))
                .thenReturn(List.of(existing));

        Movie result = movieService.getOrFetchMovie("matrix");

        assertEquals(existing, result);

        verifyNoInteractions(omdbService, omdbMovieFactory);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void getOrFetchMovieReturnsNullWhenOmdbMappingReturnsNull() {
        OmdbMovieResponse response = new OmdbMovieResponse();

        when(movieRepository.findByTitleIgnoreCase("unknown"))
                .thenReturn(List.of());

        when(omdbService.searchMovieByTitle("unknown"))
                .thenReturn(response);

        when(omdbMovieFactory.toMovie(response))
                .thenReturn(null);

        assertNull(movieService.getOrFetchMovie("unknown"));

        verify(movieRepository, never()).save(any());
    }

    @Test
    void getOrFetchMovieReturnsExistingMovieByRealTitle() {
        OmdbMovieResponse response = new OmdbMovieResponse();

        Movie mapped = movie("The Matrix", null);
        Movie existing = movie("The Matrix", 3L);

        when(movieRepository.findByTitleIgnoreCase("matrix"))
                .thenReturn(List.of());

        when(omdbService.searchMovieByTitle("matrix"))
                .thenReturn(response);

        when(omdbMovieFactory.toMovie(response))
                .thenReturn(mapped);

        when(movieRepository.findByTitleIgnoreCase("The Matrix"))
                .thenReturn(List.of(existing));

        Movie result = movieService.getOrFetchMovie("matrix");

        assertEquals(existing, result);

        verify(movieRepository, never()).save(mapped);
    }

    @Test
    void getOrFetchMovieSavesNewMovieWhenNotExisting() {
        OmdbMovieResponse response = new OmdbMovieResponse();

        Movie mapped = movie("Arrival", null);
        Movie saved = movie("Arrival", 10L);

        when(movieRepository.findByTitleIgnoreCase("arrival"))
                .thenReturn(List.of());

        when(omdbService.searchMovieByTitle("arrival"))
                .thenReturn(response);

        when(omdbMovieFactory.toMovie(response))
                .thenReturn(mapped);

        when(movieRepository.findByTitleIgnoreCase("Arrival"))
                .thenReturn(List.of());

        when(movieRepository.save(mapped))
                .thenReturn(saved);

        Movie result = movieService.getOrFetchMovie("arrival");

        assertEquals(saved, result);
    }

    private Movie movie(String title, Long id) {
        Movie movie = new Movie();
        movie.setId(id);
        movie.setTitle(title);
        return movie;
    }

    @Test
    void searchMoviesReturnsEmptyListWhenNothingMatches() {
        when(movieRepository.findByTitleIgnoreCase("zzz")).thenReturn(List.of());

        assertTrue(movieService.searchMovies("zzz").isEmpty());
    }

    @Test
    void getMovieByIdReturnsEmptyForMaximumLongId() {
        when(movieRepository.findById(Long.MAX_VALUE)).thenReturn(Optional.empty());

        assertTrue(movieService.getMovieById(Long.MAX_VALUE).isEmpty());

        verifyNoInteractions(movieViewService);
    }

    @Test
    void deleteMovieDoesNotCallDeleteWhenMovieMissing() {
        when(movieRepository.findById(0L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> movieService.deleteMovie(0L));

        verify(movieRepository, never()).delete(any());
    }

    @Test
    void saveMoviePropagatesRepositoryException() {
        Movie movie = new Movie();
        when(movieRepository.save(movie))
                .thenThrow(new IllegalStateException("Title must not be null"));

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> movieService.saveMovie(movie));

        assertEquals("Title must not be null", exception.getMessage());
    }

    @Test
    void getOrFetchMovieReturnsFirstWhenSeveralMoviesShareTitle() {
        Movie first = movieWithTitle("Dune", 1L);
        Movie second = movieWithTitle("Dune", 2L);
        when(movieRepository.findByTitleIgnoreCase("dune")).thenReturn(List.of(first, second));

        Movie result = movieService.getOrFetchMovie("dune");

        assertSame(first, result);
        verifyNoInteractions(omdbService, omdbMovieFactory);
    }

    @Test
    void getOrFetchMovieReturnsNullWhenOmdbReturnsNothing() {
        when(movieRepository.findByTitleIgnoreCase("ghost")).thenReturn(List.of());
        when(omdbService.searchMovieByTitle("ghost")).thenReturn(null);

        assertNull(movieService.getOrFetchMovie("ghost"));

        verify(omdbMovieFactory).toMovie(null);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void getOrFetchMoviePropagatesOmdbFailureAndSavesNothing() {
        when(movieRepository.findByTitleIgnoreCase("matrix")).thenReturn(List.of());
        when(omdbService.searchMovieByTitle("matrix"))
                .thenThrow(new IllegalStateException("OMDb unavailable"));

        assertThrows(IllegalStateException.class,
                () -> movieService.getOrFetchMovie("matrix"));

        verifyNoInteractions(omdbMovieFactory);
        verify(movieRepository, never()).save(any());
    }

    private Movie movieWithTitle(String title, Long id) {
        Movie movie = new Movie();
        movie.setId(id);
        movie.setTitle(title);
        return movie;
    }
}