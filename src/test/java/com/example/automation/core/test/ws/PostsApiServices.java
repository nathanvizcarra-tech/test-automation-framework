package com.example.automation.core.test.ws;

import io.restassured.response.Response;

import java.util.Map;

/** Service wrapper for the /posts resource of https://jsonplaceholder.typicode.com */
public class PostsApiServices extends ApiServices {

    private static final Map<String, String> JSON_HEADERS = Map.of("Content-Type", "application/json; charset=UTF-8");

    private PostsApiServices() {
    }

    public static Response getPost(String baseUrl, int id) {
        return sendGETRequest(baseUrl + "/posts/" + id, Map.of(), Map.of());
    }

    public static Response getPostsByUser(String baseUrl, int userId) {
        return sendGETRequest(baseUrl + "/posts", Map.of("userId", String.valueOf(userId)), Map.of());
    }

    public static Response createPost(String baseUrl, String jsonBody) {
        return sendPOSTRequest(baseUrl + "/posts", Map.of(), JSON_HEADERS, jsonBody);
    }
}
