package com.RestAssuredDemo;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class GetRequest {
	public static void main(String[] args) {
		
		Response response = RestAssured.get("https://dummy.restapiexample.com/");
		
		System.out.println("Status Code : " + response.getStatusCode());
		
		System.out.println("Complete Response :");
		System.out.println(response.asPrettyString());
		
		System.out.println("Response Body : ");
		System.out.println(response.getBody().asPrettyString());
		
		System.out.println("Status Line : " +response.getStatusLine());
	}

}