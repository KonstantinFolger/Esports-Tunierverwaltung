package at.htl.api;

import at.htl.workloads.tournament.TournamentStatus;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class MatchResultResourceTest {

    @Inject
    TournamentTestDataFactory testData;

    @Test
    void recordResultFinishesMatchAndStartsPlannedTournament() {
        var matchId = testData.createGroupMatch(TournamentStatus.PLANNED);

        post(matchId, 2, 1)
                .statusCode(200)
                .body("id", is(matchId.intValue()))
                .body("status", is("FINISHED"))
                .body("team1Score", is(2))
                .body("team2Score", is(1))
                .body("type", is("GROUP"));

        assertEquals(TournamentStatus.RUNNING, testData.tournamentStatusOfMatch(matchId));
    }

    @Test
    void recordingTwiceReturns409() {
        var matchId = testData.createGroupMatch(TournamentStatus.RUNNING);
        post(matchId, 1, 1).statusCode(200);

        post(matchId, 2, 0)
                .statusCode(409)
                .body("field", is("matchId"));
    }

    @Test
    void finishedTournamentReturns409() {
        var matchId = testData.createGroupMatch(TournamentStatus.FINISHED);

        post(matchId, 1, 0).statusCode(409);
    }

    @Test
    void invalidPlayoffScoreReturns400() {
        var matchId = testData.createPlayoffMatch(TournamentStatus.RUNNING, 3);

        post(matchId, 1, 1)
                .statusCode(400)
                .body("field", is("team1Score"));
        post(matchId, 2, 1).statusCode(200);
    }

    @Test
    void negativeScoreReturns400() {
        var matchId = testData.createGroupMatch(TournamentStatus.RUNNING);

        post(matchId, -1, 0)
                .statusCode(400)
                .body("field", is("team1Score"));
    }

    @Test
    void unknownMatchReturns404() {
        post(999999L, 1, 0)
                .statusCode(404)
                .body("field", is("matchId"));
    }

    private ValidatableResponse post(Long matchId, int team1Score, int team2Score) {
        return given()
                .contentType(ContentType.JSON)
                .body(Map.of("matchId", matchId, "team1Score", team1Score, "team2Score", team2Score))
                .when().post("/api/use-cases/record-result")
                .then();
    }
}
