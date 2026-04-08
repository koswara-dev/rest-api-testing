package com.juaracoding;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.cdimascio.dotenv.Dotenv;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

import java.util.Map;

public class ReqresApiUsers {

    String apiKey;
    Dotenv dotenv = Dotenv.load();

    @BeforeClass
    public void setUp() {
        System.out.println("Set Up Test");
        RestAssured.baseURI = "https://reqres.in/api";
        // Jika push ke github, pastikan untuk menyimpan API key di file .env dan menambahkan .env ke .gitignore
        apiKey = dotenv.get("X_API_KEY");
    }

    @DataProvider(name = "userData")
    public Object[][] userData() {
        return new Object[][] {
            {"morpheus", "leader"},
            {"neo", "qa engineer"},
            {"trinity", "hacker"}
        };
    }

    @Test(description = "Get List Users Page 2")
    public void testGetListUsers() {
        System.out.println("Test Get List Users Page 2");
        Response response = given()
            .header("x-api-key", apiKey)
            .queryParam("page", 2)
        .when()
            .get("/users")
        .then()
            .statusCode(200)
        .extract().response();

        int page = response.path("page");
        String firstName = response.path("data[0].first_name");
        Assert.assertEquals(page, 2);
        Assert.assertEquals(firstName, "Michael");
    }

    @Test(description = "Get Single User")
    public void testGetSingleUser() {
        System.out.println("Test Get Single User");
        Response response = given()
            .header("x-api-key", apiKey)
        .when()
            .get("/users/2")
        .then()
            .statusCode(200)
        .extract().response();

        String firstName = response.path("data.first_name");
        Assert.assertEquals(firstName, "Janet");
    }

    @Test(description = "Create New User", dataProvider = "userData")
    public void testCreateNewUser(String name, String job) {
        System.out.println("Test Create New User");

        Response response = given()
            .header("x-api-key", apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("name", name, "job", job))
        .when()
            .post("/users")
        .then()
            .statusCode(201)
        .extract().response();

        String createdName = response.path("name");
        Assert.assertEquals(createdName, name);
        String createdJob = response.path("job");
        Assert.assertEquals(createdJob, job);
    }

    @Test(description = "Update User")
    public void testUpdateUser() {
        System.out.println("Test Update User");
        String name = "morpheus";
        String job = "zion resident";

        Response response = given()
            .header("x-api-key", apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("name", name, "job", job))
        .when()
            .put("/users/2")
        .then()
            .statusCode(200)
        .extract().response();

        String updatedName = response.path("name");
        String updatedJob = response.path("job");
        Assert.assertEquals(updatedName, "morpheus");
        Assert.assertEquals(updatedJob, "zion resident");
    }

    @Test(description = "Delete User")
    public void testDeleteUser() {
        System.out.println("Test Delete User");
        String userId = "2";
        given()
            .header("x-api-key", apiKey)
        .when()
            .delete("/users/{id}", userId)
        .then()
            .statusCode(204);
    }

    @Test(description = "Get Single User Not Found")
    public void testGetSingleUserNotFound() {
        System.out.println("Test Get Single User Not Found");
        given()
            .header("x-api-key", apiKey)
        .when()
            .get("/users/999")
        .then()
            .statusCode(404);
    }

    @Test(description = "HTTP Status Code 401 Unauthorized")
    public void testUnauthorizedAccess() {
        System.out.println("Test HTTP Status Code 401 Unauthorized");
        given()
            .header("x-api-key", "invalid_api_key")
        .when()
            .get("/users")
        .then()
            .statusCode(401);
    }
}