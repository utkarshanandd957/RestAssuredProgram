package com.RestAssuredDemo;

import org.json.JSONObject;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import io.restassured.RestAssured; 

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BDDRestAssuredTest {

    @BeforeTest
    public void setup() {

        RestAssured.baseURI =
                "https://jsonplaceholder.typicode.com";
    }

    @Test
    public void testPostRequestBDD() {

        System.out.println("==== BDD Approach ====");

        // Create JSON Request Body
        JSONObject requestBody = new JSONObject();

        requestBody.put("title", "Test Post BDD");
        requestBody.put("body", "This is a test post body using BDD");
        requestBody.put("userId", 2);

        System.out.println("Request Body:");
        System.out.println(requestBody.toString(4));

        // Given - When - Then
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
                .contentType(containsString("application/json"))
                .body("title", equalTo("Test Post BDD"))
                .body("body", equalTo("This is a test post body using BDD"))
                .body("userId", equalTo(2))
                .body("id", notNullValue())
                .time(lessThan(5000L));
    }
}