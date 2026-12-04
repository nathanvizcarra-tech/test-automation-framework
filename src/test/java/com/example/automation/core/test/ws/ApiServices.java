package com.example.automation.core.test.ws;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.automation.core.entity.EnvironmentInfo;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.LogHelper;
import com.example.automation.core.helper.ParameterHelper;
import com.example.automation.core.ws.WebServicesBase;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.commons.codec.binary.Base64;
import org.testng.Assert;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static io.restassured.RestAssured.given;

/**
 * Generic REST helpers built on REST Assured. Create one subclass per API/service under test
 * (see {@link SampleApiServices}) and keep endpoint-specific calls there.
 */
public class ApiServices extends WebServicesBase {
    private static final LogHelper logger = LogHelper.getInstance();
    private static final String ID_TOKEN = "idToken";
    private static final Properties profile = ParameterHelper.getProperties();

    @SuppressWarnings("squid:S1118")
    public ApiServices() {
        throw new UnsupportedOperationException();
    }

    protected static String getToken(EnvironmentInfo environmentInfo) {
        JsonPath jsonPath = getTokenJsonPath(environmentInfo);

        // Adjust the JSON paths to match your auth service response
        String token = jsonPath.get("tokens.idToken");
        if (token == null || token.isEmpty()) {
            token = jsonPath.get(ID_TOKEN);
        }
        return token;
    }

    protected static Map<String, String> generateAuthorizationHeaders(EnvironmentInfo environmentInfo) {
        return generateAuthorizationHeaders(getToken(environmentInfo));
    }

    protected static void setHeaderXApiKey(Map<String, String> headerMap, String apiKey) {
        String apiKeyValue = profile.getProperty(apiKey);
        headerMap.put("x-api-key", apiKeyValue);
    }

    protected static Map<String, String> generateAuthorizationHeaders(String token) {
        final Map<String, String> headerMap = new HashMap<>();
        headerMap.put("Authorization", "Bearer " + token);
        headerMap.put("Content-Type", "application/json");
        return headerMap;
    }

    public static JsonPath getTokenJsonPath(EnvironmentInfo environmentInfo) {
        // Send hash map with login creds.
        Map<String, String> authInfo = new HashMap<>();
        authInfo.put("username", environmentInfo.getUsername());
        authInfo.put("password", environmentInfo.getPassword());
        authInfo.put("clientId", environmentInfo.getClientId());

        // Format login creds to JSON and attempt to login
        Response tokenResponse = given()
                .relaxedHTTPSValidation()
                .baseUri(environmentInfo.getAuthUrl())
                .contentType(ContentType.JSON)
                .body(authInfo)
                .when().post()
                .then().log().ifError()
                .statusCode(200).extract().response();

        return tokenResponse.getBody().jsonPath();
    }

    public static String getTokenBasicAuth(EnvironmentInfo environmentInfo) {
        // Send hash map with login creds.
        Map<String, String> body = new HashMap<>();
        body.put("grant_type", "client_credentials");
        // Format login creds to JSON and attempt to login
        Response tokenResponse = given()
                .relaxedHTTPSValidation()
                .baseUri(environmentInfo.getAuthUrl())
                .auth().preemptive().basic(environmentInfo.getUsername(), environmentInfo.getPassword())
                .contentType("application/json")
                .body(body)
                .when().post()
                .then().log().all()
                .assertThat().statusCode(200).extract().response();
        // Parse response and get JSON Web Token
        String token = tokenResponse.getBody().jsonPath().getString("access_token");
        logger.info(token);

        // Return the token value
        return token;
    }

    public static Map<String, String> decodeTokenBody(String token) {
        String[] splitString = token.split("\\.");
        String base64EncodedBody = splitString[1];

        Base64 base64Url = new Base64(true);

        byte[] decodedBytes = base64Url.decode(base64EncodedBody);

        ObjectMapper mapper = new ObjectMapper();

        Map<String, String> tokenBodyMap = new HashMap<>();

        try {
            tokenBodyMap = mapper.readValue(decodedBytes, new TypeReference<Map<String, String>>() {
            });
        } catch (IOException e) {
            logger.error(Arrays.toString(e.getStackTrace()));
        }

        return tokenBodyMap;
    }

    public static RequestSpecification getRequestSpecification(Map<String, String> headerMap) {
        // Build header
        RequestSpecBuilder builder = new RequestSpecBuilder();
        for (Map.Entry<String, String> entry : headerMap.entrySet()) {
            builder.addHeader(entry.getKey(), entry.getValue());
        }

        return builder.build();
    }

    protected static Response sendGETRequest(String url,
                                             Map<String, String> params,
                                             Map<String, String> headers) {
        return given()
                .relaxedHTTPSValidation()
                .baseUri(url)
                .params(params)
                .headers(headers)
                .when()
                .get()
                .then()
                .log().ifError()
                .extract()
                .response();
    }

    protected static Response sendGETRequestNoEncoding(String url,
                                                       Map<String, String> params,
                                                       Map<String, String> headers) {
        return given()
                .relaxedHTTPSValidation()
                .urlEncodingEnabled(false)
                .baseUri(url)
                .params(params)
                .headers(headers)
                .when()
                .get()
                .then()
                .log().ifError()
                .extract()
                .response();

    }

    protected static Response sendPOSTRequest(String url,
                                              Map<String, String> params,
                                              Map<String, String> headers,
                                              Map<String, String> body) {
        return given()
                .relaxedHTTPSValidation()
                .baseUri(url)
                .params(params)
                .headers(headers)
                .body(body)
                .log().all() // Logging the request
                .when()
                .post()
                .then()
                .log().ifError()
                .extract()
                .response();
    }

    protected static Response sendPOSTRequest(String url,
                                              Map<String, String> params,
                                              Map<String, String> headers,
                                              String body) {
        return given()
                .relaxedHTTPSValidation()
                .baseUri(url)
                .queryParams(params)
                .headers(headers)
                .body(body)
                .log().all() // Logging the request
                .when()
                .post()
                .then()
                .log().ifError()
                .extract()
                .response();
    }

    public static Response sendPOSTRequestWithStringBody(
            String requestUrl, RequestSpecification specification, String body) {

        return given()
                .relaxedHTTPSValidation()
                .spec(specification)
                .contentType(ContentType.JSON)
                .when()
                .body(body)
                .post(requestUrl)
                .then()
                .statusCode(Constants.STATUS_CODE_OK)
                .extract().response();
    }

    public static Response sendPOSTRequestWithFullLog(
            String requestUrl, RequestSpecification specification, String body) {

        return given()
                .relaxedHTTPSValidation()
                .spec(specification)
                .contentType(ContentType.JSON)
                .when()
                .body(body)
                .log().all()
                .post(requestUrl)
                .then()
                .log().all()
                .extract().response();
    }

    protected static Response sendPOSTRequestWithFormData(String url,
                                                          Map<String, Object> formData,
                                                          RequestSpecification specification) {
        RequestSpecification requestSpecification = given()
                .relaxedHTTPSValidation()
                .baseUri(url)
                .spec(specification)
                .log().all();

        for (Map.Entry<String, Object> entry : formData.entrySet()) {
            if (entry.getValue() instanceof String) {
                requestSpecification.multiPart(entry.getKey(), (String) entry.getValue());
            } else if (entry.getValue() instanceof File) {
                requestSpecification.multiPart(entry.getKey(), (File) entry.getValue());
            }
        }

        return requestSpecification
                .contentType("multipart/form-data")
                .when()
                .post()
                .then()
                .log().ifError()
                .extract()
                .response();
    }

    protected static Response sendPUTRequest(String url,
                                             Map<String, String> params,
                                             Map<String, String> headers,
                                             Map<String, String> body) {
        return given()
                .relaxedHTTPSValidation()
                .baseUri(url)
                .params(params)
                .headers(headers)
                .body(body)
                .when()
                .put()
                .then()
                .log().ifError()
                .extract()
                .response();

    }

    protected static Response sendDELETERequest(String url,
                                                Map<String, String> params,
                                                Map<String, String> headers,
                                                Map<String, String> body) {
        return given()
                .relaxedHTTPSValidation()
                .baseUri(url)
                .params(params)
                .headers(headers)
                .body(body)
                .when()
                .delete()
                .then()
                .log().ifError()
                .extract()
                .response();
    }
}
