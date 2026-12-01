package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class TournamentResourceTest {

    @Test
    void listContainsSeededTournamentsWithVenueAndTeamCount() {
        given()
                .when().get("/api/tournaments")
                .then()
                .statusCode(200)
                .body("name", hasItem("Vienna Masters 2026"))
                .body("find { it.name == 'Vienna Masters 2026' }.status", is("RUNNING"))
                .body("find { it.name == 'Vienna Masters 2026' }.venue.city", is("Wien"))
                .body("find { it.name == 'Vienna Masters 2026' }.registeredTeams", is(4))
                .body("find { it.name == 'Online Spring Series 2027' }.venue", nullValue())
                .body("find { it.name == 'Online Spring Series 2027' }.registeredTeams", is(0));
    }

    @Test
    void findByIdReturnsTournament() {
        int id = given()
                .when().get("/api/tournaments")
                .then().statusCode(200)
                .extract().path("find { it.name == 'Styrian Open 2026' }.id");

        given()
                .when().get("/api/tournaments/{id}", id)
                .then()
                .statusCode(200)
                .body("id", is(id))
                .body("name", is("Styrian Open 2026"))
                .body("startDate", is("2026-09-05"))
                .body("prizePool", notNullValue())
                .body("venue.name", is("Messe Graz"))
                .body("registeredTeams", is(3));
    }

    @Test
    void unknownTournamentReturns404() {
        given()
                .when().get("/api/tournaments/{id}", 999999)
                .then()
                .statusCode(404)
                .body("field", is("id"));
    }

    @Test
    void teamsOfTournamentAreSortedByName() {
        given()
                .when().get("/api/tournaments/{id}/teams", tournamentId("Styrian Open 2026"))
                .then()
                .statusCode(200)
                .body("tag", contains("ALW", "DDR", "GRZ"));
    }

    @Test
    void matchesContainGroupAndPlayoffMatches() {
        given()
                .when().get("/api/tournaments/{id}/matches", tournamentId("Vienna Masters 2026"))
                .then()
                .statusCode(200)
                .body("$", hasSize(5))
                .body("[0].type", is("GROUP"))
                .body("[0].groupName", is("A"))
                .body("[0].team1.tag", is("LNX"))
                .body("[0].team2.tag", is("DDR"))
                .body("[0].status", is("FINISHED"))
                .body("[0].team1Score", is(2))
                .body("[0].playoffRound", nullValue())
                .body("[4].type", is("PLAYOFF"))
                .body("[4].groupName", nullValue())
                .body("[4].playoffRound", is(1))
                .body("[4].bestOf", is(3))
                .body("[4].status", is("SCHEDULED"))
                .body("[4].team1Score", nullValue());
    }

    @Test
    void standingsAreCalculatedPerGroup() {
        given()
                .when().get("/api/tournaments/{id}/standings", tournamentId("Vienna Masters 2026"))
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].groupName", is("A"))
                .body("[0].rows.tag", contains("ALW", "LNX", "GRZ", "DDR"))
                .body("[0].rows.points", contains(4, 3, 1, 0))
                .body("[0].rows.played", contains(2, 2, 1, 1))
                .body("[0].rows[0].wins", is(1))
                .body("[0].rows[0].draws", is(1))
                .body("[0].rows[0].losses", is(0))
                .body("[0].rows[0].scoreFor", is(3))
                .body("[0].rows[0].scoreAgainst", is(1));
    }

    @Test
    void tournamentWithoutMatchesHasEmptyMatchesAndStandings() {
        int id = tournamentId("Online Spring Series 2027");
        given().when().get("/api/tournaments/{id}/matches", id).then().statusCode(200).body("$", hasSize(0));
        given().when().get("/api/tournaments/{id}/standings", id).then().statusCode(200).body("$", hasSize(0));
    }

    @Test
    void subResourcesOfUnknownTournamentReturn404() {
        given().when().get("/api/tournaments/{id}/teams", 999999).then().statusCode(404);
        given().when().get("/api/tournaments/{id}/matches", 999999).then().statusCode(404);
        given().when().get("/api/tournaments/{id}/standings", 999999).then().statusCode(404);
    }

    private int tournamentId(String name) {
        return given()
                .when().get("/api/tournaments")
                .then().statusCode(200)
                .extract().path("find { it.name == '" + name + "' }.id");
    }
}
