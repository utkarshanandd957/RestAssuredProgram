package com.RestAssuredpriority;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import org.json.JSONObject;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class CompleteAPITest {

    @BeforeTest
    public void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
        RestAssured.basePath = "";   // NO space
    }

    @Test(priority = 1)
    public void testingTraditionalApproach() {

        System.out.println("TRADITIONAL APPROACH");

        JSONObject requestBody = new JSONObject();
        requestBody.put("title", "TRADITIONAL APPROACH");
        requestBody.put("body", "TRADITIONAL APPROACH");
        requestBody.put("userId", 1);

        RequestSpecification request = given();
        request.header("Content-Type", "application/json");
        request.body(requestBody.toString());

        Response response = request.post("/posts");

        System.out.println("Response Body: " + response.getBody().asString());
        System.out.println("Status Code: " + response.getStatusCode());
    }

    @Test(priority = 2)
    public void testingPostRequestBDD() {

        System.out.println("BDD APPROACH");

        JSONObject requestBody = new JSONObject();
        requestBody.put("title", "BDD APPROACH");
        requestBody.put("body", "BDD APPROACH");
        requestBody.put("userId", 2);

        given()
            .log().all()
            .header("Content-Type", "application/json")
            .body(requestBody.toString())
        .when()
            .post("/posts")
        .then()
            .log().all()
            .statusCode(201)
            .statusLine(containsString("201"))
            .contentType("application/json")
            .body("title", equalTo("BDD APPROACH"))
            .body("body", equalTo("BDD APPROACH"))
            .body("userId", equalTo(2))
            .body("id", notNullValue())
            .time(lessThan(6000L));
    }

    @Test(priority = 3)
    public void testingPostRequestBDDExtraction() {

        System.out.println("BDD APPROACH WITH EXTRACTION");

        JSONObject requestBody = new JSONObject();
        requestBody.put("title", "BDD APPROACH WITH EXTRACTION");
        requestBody.put("body", "BDD APPROACH WITH EXTRACTION");
        requestBody.put("userId", 3);

        Response response = given()
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .extract()
                .response();

        printResponseDetails(response, "BDD Extraction");
    }

    private void printResponseDetails(Response response, String approach) {

        System.out.println("\n--- " + approach + " Response Details ---");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Status Line: " + response.getStatusLine());
        System.out.println("Content Type: " + response.getContentType());
        System.out.println("Response Time: " + response.getTime() + " ms");
        System.out.println("Response Body: " + response.getBody().asString());
        System.out.println("Complete Response: " + response.asString());
    }
}