package com.juaracoding;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.cdimascio.dotenv.Dotenv;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

import java.util.Map;

public class TmdbApi {

    String accessToken;
    Dotenv dotenv = Dotenv.load();
    String requestToken;

    @BeforeClass
    public void setUp() {
        System.out.println("Set Up Test");
        RestAssured.baseURI = "https://api.themoviedb.org/3";
        // Jika push ke github, pastikan untuk menyimpan ACCESS_TOKEN di file .env dan menambahkan .env ke .gitignore
        accessToken = dotenv.get("ACCESS_TOKEN");
    }

    @Test(description = "Create Request Token")
    public void testCreateRequestToken() {
        System.out.println("Test Create Request Token");
        Response response = given()
            .header("Authorization", "Bearer " + accessToken)
        .when()
            .get("/authentication/token/new")
        .then()
            .statusCode(200)
            .extract().response();

        requestToken = response.path("request_token");
        System.out.println("Request Token: " + requestToken);
    }

    @Test(description = "Create Session Invalid Access Token", dependsOnMethods = "testCreateRequestToken")
    public void testCreateSession() {
        System.out.println("Test Create Session Invalid Access Token");
        Response response = given()
            .header("Authorization", "Bearer " + accessToken)
            .header("Content-Type", "application/json")
            .body(Map.of("request_token", requestToken))
        .when()
            .post("/authentication/session/new")
        .then()
            .statusCode(401)
            .extract().response();

        System.out.println(requestToken);

        Assert.assertEquals(response.path("status_message"), "Session denied.");
        Assert.assertFalse(response.path("success"), "Session creation should fail");
    }

    @Test(description = "Validate Access Token")
    public void testValidateAccessToken() {
        System.out.println("Test Validate Access Token");
        Response response = given()
            .header("Authorization", "Bearer " + accessToken)
        .when()
            .get("/authentication")
        .then()
            .statusCode(200)
            .extract().response();

        Assert.assertTrue(response.path("success"), "Access token validation should succeed");
    }

    // Testing Movie List Now Playing
    @Test(description = "Get Movie List Now Playing")
    public void testGetMovieListNowPlaying() {
        System.out.println("Test Get Movie List Now Playing");
        Response response = given()
            .header("Authorization", "Bearer " + accessToken)
            .queryParam("language", "en-US")
        .when()
            .get("/movie/now_playing")
        .then()
            .statusCode(200)
            .extract().response();

        int page = response.path("page");
        String firstMovieTitle = response.path("results[0].title");
        Assert.assertNotNull(response.path("results"), "Results should not be null");
        Assert.assertEquals(page, 1, "Page should be 1");
        Assert.assertNotNull(firstMovieTitle, "Your Heart Will Be Broken");

    }
}