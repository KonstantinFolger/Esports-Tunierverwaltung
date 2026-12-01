package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;

@QuarkusTest
class MatchScheduleResourceTest {
    private int tournamentId;
    private int linzId;
    private int alpineId;

    @BeforeEach
    void loadDemoTeams() {
        tournamentId = given().when().get("/api/tournaments").then().statusCode(200)
                .extract().path("find { it.name == 'Austrian Winter Cup 2026' }.id");
        var teams = given().when().get("/api/tournaments/" + tournamentId + "/teams").then()
                .statusCode(200).extract();
        linzId = teams.path("find { it.tag == 'LNX' }.id");
        alpineId = teams.path("find { it.tag == 'ALW' }.id");
    }

    @Test
    void schedulesReschedulesAndCancelsAMatch() {
        int matchId = given().contentType("application/json").body(groupMatch(linzId, alpineId))
                .when().post("/api/use-cases/schedule-match").then().statusCode(201)
                .body("status", equalTo("SCHEDULED"))
                .body("type", equalTo("GROUP"))
                .extract().path("id");

        given().contentType("application/json").body("""
                        {"scheduledAt":"2026-12-13T16:30:00"}
                        """)
                .when().put("/api/matches/" + matchId + "/schedule").then().statusCode(200)
                .body("scheduledAt", equalTo("2026-12-13T16:30:00"));
        given().when().delete("/api/matches/" + matchId).then().statusCode(204);
        given().when().get("/api/tournaments/" + tournamentId + "/matches").then()
                .statusCode(200).body("id", not(hasItem(matchId)));
        given().when().delete("/api/matches/" + matchId).then().statusCode(404);
    }

    @Test
    void rejectsTheSameTeamOnBothSides() {
        given().contentType("application/json").body(groupMatch(linzId, linzId))
                .when().post("/api/use-cases/schedule-match").then().statusCode(400)
                .body("field", equalTo("team2Id"));
    }

    @Test
    void rejectsATeamWithoutRegistration() {
        given().contentType("application/json").body(groupMatch(linzId, Integer.MAX_VALUE))
                .when().post("/api/use-cases/schedule-match").then().statusCode(400)
                .body("field", equalTo("team2Id"));
    }

    private String groupMatch(int team1Id, int team2Id) {
        return """
                {"tournamentId":%d,"team1Id":%d,"team2Id":%d,"scheduledAt":"2026-12-12T18:00:00",
                 "type":"GROUP","groupName":"A"}
                """.formatted(tournamentId, team1Id, team2Id);
    }
}
