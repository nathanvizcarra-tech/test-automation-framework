package com.example.automation.core.test.ws;

import io.restassured.response.Response;

import java.util.HashMap;

/**
 * Sample service wrapper. Add one class like this per API you test and keep endpoint details here.
 */
public class SampleApiServices extends ApiServices {

    public static Response getResource(String url) {
        return sendGETRequest(url, new HashMap<>(), new HashMap<>());
    }
}
