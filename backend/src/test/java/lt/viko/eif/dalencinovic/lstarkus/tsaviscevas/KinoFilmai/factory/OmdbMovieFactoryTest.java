package lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.factory;

import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.dto.OmdbMovieResponse;
import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.model.*;
import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testų klasė, tikrinanti OmdbMovieFactory veikimą.
 */
@ExtendWith(MockitoExtension.class)
class OmdbMovieFactoryTest {

    @Mock private RatedRepository ratedRepository;
    @Mock private GenreRepository genreRepository;
    @Mock private ActorRepository actorRepository;
    @Mock private DirectorRepository directorRepository;
    @Mock private WriterRepository writerRepository;
    @Mock private LanguageRepository languageRepository;
    @Mock private CountryRepository countryRepository;

    private OmdbMovieFactory factory;

    @BeforeEach
    void setUp() {
        factory = new OmdbMovieFactory(ratedRepository, genreRepository, actorRepository,
                directorRepository, writerRepository, languageRepository, countryRepository);
    }

    @Test
    void toMovieMapsFullOmdbResponseAndCreatesMissingReferenceData() {
        OmdbMovieResponse response = validResponse();
        OmdbMovieResponse.OmdbRatingResponse ratingResponse = new OmdbMovieResponse.OmdbRatingResponse();
        ratingResponse.setSource("Internet Movie Database");
        ratingResponse.setValue("8.8/10");
        response.setRatings(List.of(ratingResponse));

        when(ratedRepository.findByTitle("PG-13")).thenReturn(Optional.empty());
        when(ratedRepository.save(any(Rated.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(genreRepository.findByTitle(anyString())).thenReturn(Optional.empty());
        when(genreRepository.save(any(Genre.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(actorRepository.findByFirstNameAndLastName(anyString(), anyString())).thenReturn(Optional.empty());
        when(actorRepository.save(any(Actor.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(directorRepository.findByFirstNameAndLastName(anyString(), anyString())).thenReturn(Optional.empty());
        when(directorRepository.save(any(Director.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(writerRepository.findByFirstNameAndLastName(anyString(), anyString())).thenReturn(Optional.empty());
        when(writerRepository.save(any(Writer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(languageRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(languageRepository.save(any(Language.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(countryRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(countryRepository.save(any(Country.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Movie movie = factory.toMovie(response);

        assertEquals("Inception", movie.getTitle());
        assertEquals("2010", movie.getYear());
        assertEquals("16 Jul 2010", movie.getReleased());
        assertEquals("148 min", movie.getRuntime());
        assertEquals("A thief enters dreams.", movie.getPlot());
        assertEquals("Won 4 Oscars", movie.getAwards());
        assertEquals("poster.jpg", movie.getPoster());
        assertEquals("PG-13", movie.getRated().getTitle());
        assertEquals(List.of("Action", "Sci-Fi"), movie.getGenres().stream().map(Genre::getTitle).toList());
        assertEquals("Leonardo", movie.getActors().get(0).getFirstName());
        assertEquals("DiCaprio", movie.getActors().get(0).getLastName());
        assertEquals("Christopher", movie.getDirectors().get(0).getFirstName());
        assertEquals("Nolan", movie.getDirectors().get(0).getLastName());
        assertEquals("English", movie.getLanguages().get(0).getName());
        assertEquals("USA", movie.getCountries().get(0).getName());
        assertEquals(1, movie.getRatings().size());
        assertSame(movie, movie.getRatings().get(0).getMovie());
    }

    @Test
    void toMovieReusesExistingReferenceData() {
        OmdbMovieResponse response = validResponse();
        Rated rated = new Rated("PG-13");
        Genre genre = new Genre("Action");
        Actor actor = new Actor("Leonardo", "DiCaprio");
        Director director = new Director("Christopher", "Nolan");
        Writer writer = new Writer("Jonathan", "Nolan");
        Language language = new Language("English");
        Country country = new Country("USA");

        when(ratedRepository.findByTitle("PG-13")).thenReturn(Optional.of(rated));
        when(genreRepository.findByTitle("Action")).thenReturn(Optional.of(genre));
        when(genreRepository.findByTitle("Sci-Fi")).thenReturn(Optional.of(new Genre("Sci-Fi")));
        when(actorRepository.findByFirstNameAndLastName("Leonardo", "DiCaprio")).thenReturn(Optional.of(actor));
        when(actorRepository.findByFirstNameAndLastName("Joseph", "Gordon-Levitt")).thenReturn(Optional.of(new Actor("Joseph", "Gordon-Levitt")));
        when(directorRepository.findByFirstNameAndLastName("Christopher", "Nolan")).thenReturn(Optional.of(director));
        when(writerRepository.findByFirstNameAndLastName("Jonathan", "Nolan")).thenReturn(Optional.of(writer));
        when(languageRepository.findByName("English")).thenReturn(Optional.of(language));
        when(countryRepository.findByName("USA")).thenReturn(Optional.of(country));

        Movie movie = factory.toMovie(response);

        assertSame(rated, movie.getRated());
        assertSame(genre, movie.getGenres().get(0));
        assertSame(actor, movie.getActors().get(0));
        assertSame(director, movie.getDirectors().get(0));
        assertSame(writer, movie.getWriters().get(0));
        assertSame(language, movie.getLanguages().get(0));
        assertSame(country, movie.getCountries().get(0));
        verify(ratedRepository, never()).save(any());
    }

    @Test
    void toMovieIgnoresBlankAndNotAvailableValues() {
        OmdbMovieResponse response = new OmdbMovieResponse();
        response.setTitle("Minimal");
        response.setResponse("True");
        response.setRated("N/A");
        response.setGenre(" ");
        response.setActors(null);
        response.setDirector("N/A");
        response.setWriter("");
        response.setLanguage("N/A");
        response.setCountry("   ");
        response.setRatings(null);

        when(ratedRepository.findByTitle("Unknown")).thenReturn(Optional.empty());
        when(ratedRepository.save(any(Rated.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Movie movie = factory.toMovie(response);

        assertNotNull(movie);
        assertEquals("Minimal", movie.getTitle());
        assertNotNull(movie.getRated());
        assertEquals("Unknown", movie.getRated().getTitle());
        assertTrue(movie.getGenres().isEmpty());
        assertTrue(movie.getActors().isEmpty());
        assertTrue(movie.getDirectors().isEmpty());
        assertTrue(movie.getWriters().isEmpty());
        assertTrue(movie.getLanguages().isEmpty());
        assertTrue(movie.getCountries().isEmpty());
        assertTrue(movie.getRatings().isEmpty());
        verify(ratedRepository).findByTitle("Unknown");
        verify(ratedRepository).save(any(Rated.class));
        verifyNoInteractions(genreRepository, actorRepository, directorRepository,
                writerRepository, languageRepository, countryRepository);
    }

    @Test
    void toMovieSupportsSingleWordNames() {
        OmdbMovieResponse response = validResponse();
        response.setActors("Madonna");
        response.setDirector("Prince");
        response.setWriter("Sting");
        when(ratedRepository.findByTitle(anyString())).thenReturn(Optional.of(new Rated("PG-13")));
        when(genreRepository.findByTitle(anyString())).thenAnswer(invocation -> Optional.of(new Genre(invocation.getArgument(0))));
        when(actorRepository.findByFirstNameAndLastName("Madonna", "")).thenReturn(Optional.of(new Actor("Madonna", "")));
        when(directorRepository.findByFirstNameAndLastName("Prince", "")).thenReturn(Optional.of(new Director("Prince", "")));
        when(writerRepository.findByFirstNameAndLastName("Sting", "")).thenReturn(Optional.of(new Writer("Sting", "")));
        when(languageRepository.findByName(anyString())).thenAnswer(invocation -> Optional.of(new Language(invocation.getArgument(0))));
        when(countryRepository.findByName(anyString())).thenAnswer(invocation -> Optional.of(new Country(invocation.getArgument(0))));

        Movie movie = factory.toMovie(response);

        assertEquals("Madonna", movie.getActors().get(0).getFirstName());
        assertEquals("", movie.getActors().get(0).getLastName());
        assertEquals("Prince", movie.getDirectors().get(0).getFirstName());
        assertEquals("", movie.getWriters().get(0).getLastName());
    }

    private OmdbMovieResponse validResponse() {
        OmdbMovieResponse response = new OmdbMovieResponse();
        response.setTitle("Inception");
        response.setResponse("True");
        response.setYear("2010");
        response.setReleased("16 Jul 2010");
        response.setRuntime("148 min");
        response.setPlot("A thief enters dreams.");
        response.setAwards("Won 4 Oscars");
        response.setPoster("poster.jpg");
        response.setRated("PG-13");
        response.setGenre("Action, Sci-Fi");
        response.setActors("Leonardo DiCaprio, Joseph Gordon-Levitt");
        response.setDirector("Christopher Nolan");
        response.setWriter("Jonathan Nolan");
        response.setLanguage("English");
        response.setCountry("USA");
        return response;
    }

    @Test
    void toMovieReturnsNullWhenResponseIsNull() {
        assertNull(factory.toMovie(null));

        verifyNoInteractions(ratedRepository, genreRepository, actorRepository,
                directorRepository, writerRepository, languageRepository, countryRepository);
    }

    @Test
    void toMovieReturnsNullWhenOmdbReportsResponseFalse() {
        OmdbMovieResponse response = new OmdbMovieResponse();
        response.setResponse("False");

        assertNull(factory.toMovie(response));

        verifyNoInteractions(ratedRepository, genreRepository);
    }

    @Test
    void toMovieReturnsNullWhenResponseFieldIsMissing() {
        OmdbMovieResponse response = new OmdbMovieResponse();
        response.setTitle("Has title but no response flag");

        assertNull(factory.toMovie(response));
    }

    @Test
    void toMovieAcceptsResponseFlagInAnyLetterCase() {
        OmdbMovieResponse response = minimalResponse("TRUE");
        when(ratedRepository.findByTitle("Unknown")).thenReturn(Optional.of(new Rated("Unknown")));

        Movie movie = factory.toMovie(response);

        assertNotNull(movie);
        assertEquals("Minimal", movie.getTitle());
    }

    @Test
    void toMovieReusesExistingUnknownRatedWhenRatedIsNotAvailable() {
        OmdbMovieResponse response = minimalResponse("True");
        Rated unknown = new Rated("Unknown");
        when(ratedRepository.findByTitle("Unknown")).thenReturn(Optional.of(unknown));

        Movie movie = factory.toMovie(response);

        assertSame(unknown, movie.getRated());
        verify(ratedRepository, never()).save(any());
    }

    @Test
    void toMovieCreatesNewRatedWhenTitleNotFound() {
        OmdbMovieResponse response = minimalResponse("True");
        response.setRated("NC-17");
        when(ratedRepository.findByTitle("NC-17")).thenReturn(Optional.empty());
        when(ratedRepository.save(any(Rated.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Movie movie = factory.toMovie(response);

        assertEquals("NC-17", movie.getRated().getTitle());
        verify(ratedRepository, times(1)).save(any(Rated.class));
    }

    @Test
    void toMovieSkipsEmptyElementsInCommaSeparatedList() {
        OmdbMovieResponse response = minimalResponse("True");
        response.setGenre("Drama,, ,  Comedy ,");
        when(ratedRepository.findByTitle("Unknown")).thenReturn(Optional.of(new Rated("Unknown")));
        when(genreRepository.findByTitle(anyString()))
                .thenAnswer(invocation -> Optional.of(new Genre(invocation.getArgument(0))));

        Movie movie = factory.toMovie(response);

        assertEquals(List.of("Drama", "Comedy"),
                movie.getGenres().stream().map(Genre::getTitle).toList());
        verify(genreRepository, times(2)).findByTitle(anyString());
    }

    @Test
    void toMovieKeepsMultiWordSurnameTogether() {
        OmdbMovieResponse response = minimalResponse("True");
        response.setActors("  Philip Seymour Hoffman  ");
        when(ratedRepository.findByTitle("Unknown")).thenReturn(Optional.of(new Rated("Unknown")));
        when(actorRepository.findByFirstNameAndLastName("Philip", "Seymour Hoffman"))
                .thenReturn(Optional.of(new Actor("Philip", "Seymour Hoffman")));

        Movie movie = factory.toMovie(response);

        assertEquals(1, movie.getActors().size());
        assertEquals("Philip", movie.getActors().get(0).getFirstName());
        assertEquals("Seymour Hoffman", movie.getActors().get(0).getLastName());
    }

    @Test
    void toMovieMapsAllRatingsInOrderAndLinksThemToMovie() {
        OmdbMovieResponse response = minimalResponse("True");
        response.setRatings(List.of(
                rating("Internet Movie Database", "8.8/10"),
                rating("Rotten Tomatoes", "87%"),
                rating("Metacritic", "74/100")));
        when(ratedRepository.findByTitle("Unknown")).thenReturn(Optional.of(new Rated("Unknown")));

        Movie movie = factory.toMovie(response);

        assertEquals(3, movie.getRatings().size());
        assertEquals("Internet Movie Database", movie.getRatings().get(0).getSource());
        assertEquals("74/100", movie.getRatings().get(2).getValue());
        movie.getRatings().forEach(rating -> assertSame(movie, rating.getMovie()));
    }

    private OmdbMovieResponse minimalResponse(String responseFlag) {
        OmdbMovieResponse response = new OmdbMovieResponse();
        response.setTitle("Minimal");
        response.setResponse(responseFlag);
        response.setRated("N/A");
        return response;
    }

    private OmdbMovieResponse.OmdbRatingResponse rating(String source, String value) {
        OmdbMovieResponse.OmdbRatingResponse rating = new OmdbMovieResponse.OmdbRatingResponse();
        rating.setSource(source);
        rating.setValue(value);
        return rating;
    }
}
