package lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.service;

import lt.viko.eif.dalencinovic.lstarkus.tsaviscevas.KinoFilmai.dto.OmdbMovieResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

/**
 * Testų klasė, tikrinanti OmdbService veikimą.
 * Išorinis OMDb API imituojamas naudojant MockRestServiceServer,
 * todėl realūs HTTP užklausimai nevykdomi.
 */
class OmdbServiceTest {

    private static final String API_URL = "https://www.omdbapi.com";
    private static final String API_KEY = "testApi";

    private MockRestServiceServer server;
    private OmdbService omdbService;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();

        omdbService = new OmdbService(builder.build());
        ReflectionTestUtils.setField(omdbService, "apiUrl", API_URL);
        ReflectionTestUtils.setField(omdbService, "apiKey", API_KEY);
    }

    @Test
    void searchMovieByTitleEncodesSpacesAndSpecialCharacters() {
        server.expect(requestTo(containsString("t=Fast%20%26%20Furious")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        OmdbMovieResponse result = omdbService.searchMovieByTitle("Fast & Furious");

        assertNotNull(result);
        server.verify();
    }

    @Test
    void searchMovieByTitleReturnsNullWhenBodyIsEmpty() {
        server.expect(requestTo(containsString("t=Empty")))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertNull(omdbService.searchMovieByTitle("Empty"));
    }

    @Test
    void searchMovieByTitleThrowsWhenServerFails() {
        server.expect(requestTo(containsString("t=Matrix")))
                .andRespond(withServerError());

        assertThrows(HttpServerErrorException.class,
                () -> omdbService.searchMovieByTitle("Matrix"));
    }

    @Test
    void searchMovieByTitleThrowsWhenApiKeyIsInvalid() {
        server.expect(requestTo(containsString("apikey=" + API_KEY)))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        HttpClientErrorException exception = assertThrows(HttpClientErrorException.class,
                () -> omdbService.searchMovieByTitle("Matrix"));

        assertEquals(401, exception.getStatusCode().value());
    }

    @Test
    void searchMovieByTitleThrowsWhenEndpointNotFound() {
        server.expect(requestTo(containsString("t=Matrix")))
                .andRespond(withResourceNotFound());

        assertThrows(HttpClientErrorException.NotFound.class,
                () -> omdbService.searchMovieByTitle("Matrix"));
    }
}
