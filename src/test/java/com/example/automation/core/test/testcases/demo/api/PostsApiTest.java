package com.example.automation.core.test.testcases.demo.api;

import com.example.automation.core.helper.Constants;
import com.example.automation.core.test.ws.PostsApiServices;
import com.example.automation.core.testng.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Demo API tests against https://jsonplaceholder.typicode.com (profile: demo.properties). */
public class PostsApiTest extends BaseTest {

    private String baseUrl() {
        return profile(Constants.API_BASE_URL);
    }

    @Test(description = "GET /posts/{id} returns the requested post")
    public void getPostById() {
        Response response = PostsApiServices.getPost(baseUrl(), 1);

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("id"), 1);
        Assert.assertEquals(response.jsonPath().getInt("userId"), 1);
        Assert.assertFalse(response.jsonPath().getString("title").isBlank(), "Title should not be blank");
    }

    @Test(description = "GET /posts/{id} for an unknown id returns 404")
    public void getUnknownPostReturns404() {
        Response response = PostsApiServices.getPost(baseUrl(), 99999);

        Assert.assertEquals(response.getStatusCode(), 404);
    }

    @Test(description = "GET /posts?userId= filters by user")
    public void filterPostsByUser() {
        Response response = PostsApiServices.getPostsByUser(baseUrl(), 1);

        Assert.assertEquals(response.getStatusCode(), 200);
        List<Integer> userIds = response.jsonPath().getList("userId", Integer.class);
        Assert.assertFalse(userIds.isEmpty(), "Expected at least one post for user 1");
        Assert.assertTrue(userIds.stream().allMatch(id -> id == 1), "Every post should belong to user 1: " + userIds);
    }

    @Test(description = "POST /posts echoes the created post with a new id")
    public void createPost() {
        String body = "{\"title\":\"Automation demo\",\"body\":\"Created by PostsApiTest\",\"userId\":7}";

        Response response = PostsApiServices.createPost(baseUrl(), body);

        Assert.assertEquals(response.getStatusCode(), 201);
        Assert.assertEquals(response.jsonPath().getString("title"), "Automation demo");
        Assert.assertEquals(response.jsonPath().getInt("userId"), 7);
        Assert.assertTrue(response.jsonPath().getInt("id") > 0, "Created post should have an id");
    }
}
