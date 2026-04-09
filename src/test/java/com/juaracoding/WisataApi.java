package com.juaracoding;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class WisataApi {

    String accessToken;

    @BeforeClass
    public void setUp() {
        System.out.println("Set Up Test");
        RestAssured.baseURI = "http://localhost:8080/api"; // Ganti dengan base URI yang sesuai
    }

    @Test(description = "Test API Login")
    public void testApiLogin() {
        System.out.println("Running API Login Test");
        String email = "user@digidesa.id";
        String password = "Indonesia";
        Response response = RestAssured.given()
                .contentType("application/json")
                .body(Map.of("email", email, "password", password))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract().response();
        
        accessToken = response.path("access_token");
        System.out.println("Access Token: " + accessToken);
    }

    @Test(description = "Test Get Profile", dependsOnMethods = "testApiLogin")
    public void testGetProfile() {
        System.out.println("Running Get Profile Test");
        Response response = RestAssured.given()
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get("/profile")
                .then()
                .statusCode(200)
                .extract().response();

        String message = response.path("message");
        Assert.assertEquals(message, "Welcome to your profile", "Profile message should match expected value");

    }

    @Test(description = "Test Get Profile Without Authorization", dependsOnMethods = "testApiLogin")
    public void testGetProfileWithoutAuthorization() {
        System.out.println("Running Get Profile Test Without Authorization");
        Response response = RestAssured.given()
                .when()
                .get("/profile")
                .then()
                .statusCode(401)
                .extract().response();

        String message = response.path("error");
        Assert.assertEquals(message, "Authorization header is required", "Error message should indicate missing authorization header");

    }

    @Test(description = "Role User Access Admin Dashboard", dependsOnMethods = "testApiLogin")
    public void testRoleUserAccessAdminDashboard() {
        System.out.println("Running Role User Access Admin Dashboard Test");
        Response response = RestAssured.given()
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get("/admin/dashboard")
                .then()
                .statusCode(403)
                .extract().response();

        String message = response.path("error");
        Assert.assertEquals(message, "You don't have permission to access this resource", "Error message should indicate access denied");
    }
}
