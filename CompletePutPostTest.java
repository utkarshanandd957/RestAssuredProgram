package com.RestAssuredpriority;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CompletePutPostTest {

    // ✅ FIXED BASE URL (VERY IMPORTANT)
    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    private JSONObject testUser;
    private int createdUserId;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.useRelaxedHTTPSValidation(); // SSL fix

        // Common test data
        testUser = new JSONObject();
        testUser.put("name", "Test User");
        testUser.put("email", "testuser@gmail.com");
        testUser.put("username", "testuser123");
    }

    // ✅ POST - Traditional
    @Test(priority = 1)
    public void testPostRequestTraditional() {

        System.out.println("\n========== POST REQUEST - TRADITIONAL ==========");

        JSONObject user = new JSONObject(testUser.toString());

        Response response = given()
                .header("Content-Type", "application/json")
                .body(user.toString())
        .when()
                .post("/users");

        printResponseDetails(response, "POST");

        // Assertion
        org.testng.Assert.assertEquals(response.getStatusCode(), 201);

        // Extract ID
        JSONObject responseJson = new JSONObject(response.getBody().asString());
        createdUserId = responseJson.getInt("id");

        System.out.println("Created User ID: " + createdUserId);
    }

    // ✅ PUT - Traditional (DEPENDENCY FIXED)
    @Test(priority = 2, dependsOnMethods = "testPostRequestTraditional")
    public void testPutRequestTraditional() {

        System.out.println("\n========== PUT REQUEST - TRADITIONAL ==========");

        JSONObject updatedUser = new JSONObject();
        updatedUser.put("id", createdUserId);
        updatedUser.put("name", "Updated User");
        updatedUser.put("email", "updated@gmail.com");
        updatedUser.put("username", "updateduser");

        Response response = given()
                .header("Content-Type", "application/json")
                .body(updatedUser.toString())
        .when()
                .put("/users/" + createdUserId);

        printResponseDetails(response, "PUT");

        // Assertion
        org.testng.Assert.assertEquals(response.getStatusCode(), 200);
    }

    // ✅ POST - BDD
    @Test(priority = 3)
    public void testPostRequestBDD() {

        System.out.println("\n========== POST REQUEST - BDD ==========");

        JSONObject user = new JSONObject();
        user.put("title", "BDD Test Post");
        user.put("body", "Created using BDD");
        user.put("userId", 1);

        given()
                .header("Content-Type", "application/json")
                .body(user.toString())
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .contentType("application/json")
                .body("title", equalTo("BDD Test Post"))
                .body("userId", equalTo(1))
                .body("id", notNullValue())
                .time(lessThan(6000L))
                .log().all();
    }

    // ✅ PUT - BDD
    @Test(priority = 4)
    public void testPutRequestBDD() {

        System.out.println("\n========== PUT REQUEST - BDD ==========");

        JSONObject updatedPost = new JSONObject();
        updatedPost.put("id", 1);
        updatedPost.put("title", "Updated Post");
        updatedPost.put("body", "Updated via BDD");
        updatedPost.put("userId", 1);

        given()
                .header("Content-Type", "application/json")
                .body(updatedPost.toString())
        .when()
                .put("/posts/1")
        .then()
                .statusCode(200)
                .contentType("application/json")
                .body("title", equalTo("Updated Post"))
                .body("body", equalTo("Updated via BDD"))
                .time(lessThan(6000L))
                .log().all();
    }

    // ✅ POST + PUT with Extraction (FINAL FIXED)
    @Test(priority = 5)
    public void testPostPutWithExtraction() {

        System.out.println("\n========== POST & PUT WITH EXTRACTION ==========");

        // POST
        JSONObject postData = new JSONObject();
        postData.put("title", "Extracted Post");
        postData.put("body", "Testing extraction");
        postData.put("userId", 2);

        Response postResponse = given()
                .header("Content-Type", "application/json")
                .body(postData.toString())
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .extract()
                .response();

        System.out.println("POST RESPONSE:");
        printResponseDetails(postResponse, "POST");

        // STOP if POST fails
        if (postResponse.getStatusCode() != 201) {
            throw new RuntimeException("POST failed → stopping execution");
        }

        // PUT
        JSONObject putData = new JSONObject();
        putData.put("id", 1);
        putData.put("title", "Extracted Put");
        putData.put("body", "Updated via extraction");
        putData.put("userId", 1);

        Response putResponse = given()
                .header("Content-Type", "application/json")
                .body(putData.toString())
        .when()
                .put("/posts/1")
        .then()
                .statusCode(200)
                .extract()
                .response();

        System.out.println("PUT RESPONSE:");
        printResponseDetails(putResponse, "PUT");
    }

    // ✅ COMMON METHOD (ADDED)
    private void printResponseDetails(Response response, String method) {

        System.out.println("\n--- " + method + " RESPONSE DETAILS ---");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());
        System.out.println("Status Line: " + response.getStatusLine());
        System.out.println("Content Type: " + response.getContentType());
        System.out.println("Response Time: " + response.getTime() + " ms");
        System.out.println("---------------------------------------");
    }
}