package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
class TeamResourceTest {
    @Test
    void returnsSeededTeamWithItsPlayers() {
        int tournamentId = given().when().get("/api/tournaments").then().statusCode(200)
                .extract().path("find { it.name == 'Vienna Masters 2026' }.id");
        int linzId = given().when().get("/api/tournaments/" + tournamentId + "/teams").then().statusCode(200)
                .extract().path("find { it.tag == 'LNX' }.id");

        given().when().get("/api/teams/" + linzId).then().statusCode(200)
                .body("tag", equalTo("LNX"))
                .body("foundedAt", equalTo("2019-04-01"))
                .body("members[0].nickname", equalTo("Snowbyte"))
                .body("members[0].role", equalTo("CAPTAIN"));
    }

    @Test
    void unknownTeamReturns404() {
        given().when().get("/api/teams/0").then().statusCode(404);
    }
}
