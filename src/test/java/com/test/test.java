package com.test;

import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class test {

	public static String getJwtToken() {
		// Creating payload for jwt api
		JSONObject requestBody = new JSONObject();
		requestBody.put("email", "john@mail.com");
		requestBody.put("password", "changeme");

		// jwt api calling
		Response response = RestAssured.given().header("Content-Type", "application/json").body(requestBody.toString())
				.post("https://api.escuelajs.co/api/v1/auth/login").then().extract().response();

		// Print response
		System.out.println("Login Response:\n" + response.getBody().asPrettyString());

		// Return access token
		return response.jsonPath().getString("access_token");
	}

	@Test
	public static void TC_1_VerifyProfileApiWithValidToken() {

		System.out.println("Calling jwt token api to get the access token>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
		String jwt_access_token = getJwtToken();

		System.out.println("jwt_access_token : "+jwt_access_token);
		System.out.println("Calling Profile API >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");


		// Step 1: Send a GET request to the Profile API with a valid bearer token
		Response profileApiResponse = RestAssured.given().header("Authorization", "Bearer " + jwt_access_token).when()
				.get("https://api.escuelajs.co/api/v1/auth/profile").then().extract().response();

		// Step 2: Print the API response body
		System.out.println(profileApiResponse.getBody().asPrettyString());

		// Step 3: Extract required fields from the response
		int statuscode = profileApiResponse.getStatusCode();
		String email = profileApiResponse.jsonPath().getString("email");
		String name = profileApiResponse.jsonPath().getString("name");
		String role = profileApiResponse.jsonPath().getString("role");

		// Step 4: Validate the response values using TestNG assertions
		Assert.assertEquals(statuscode, 200, "Status code should be 200,");
		Assert.assertEquals(email, "john@mail.com", "Email should match expected");
		Assert.assertEquals(name, "Jhon", "Name should match expected");
		Assert.assertEquals(role, "customer", "Role should match expected");

	}

}
