package com.example.automation.core.mobiledriver;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.example.automation.core.entity.DeviceInfo;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.FileUtils;
import com.example.automation.core.helper.LogHelper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.simple.JSONObject;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.either;
import static org.hamcrest.Matchers.equalTo;


public class Kobiton {

    private final LogHelper log = LogHelper.getInstance();

    private Response buildApiRequest(Boolean isOnline, Boolean isBooked, Boolean isHidden) {
        StringBuilder requestUrl = new StringBuilder("https://api.kobiton.com/v1/devices?");
        if (isOnline != null) {
            requestUrl.append("isOnline=").append(isOnline).append("&");
        }
        if (isBooked != null) {
            requestUrl.append("isBooked=").append(isBooked).append("&");
        }
        if (isHidden != null) {
            requestUrl.append("isHidden=").append(isHidden).append("&");
        }
        // Remove the trailing '&' if present
        if (requestUrl.charAt(requestUrl.length() - 1) == '&') {
            requestUrl.setLength(requestUrl.length() - 1);
        }

        JSONObject credential = FileUtils.readJsonFile(Constants.DEFAULT_KOBITON_CREDENTIAL_PATH);
        return given().
                relaxedHTTPSValidation().
                auth().
                preemptive().
                basic(credential.get("username").toString(), credential.get("apiKey").toString()).
                when().
                get(requestUrl.toString()).
                then().
                statusCode(200).
                contentType(ContentType.JSON).extract().response();
    }

    public void terminateSessionWithId(String sessionID) {
        String requestUrl = String.format("https://api.kobiton.com/v2/sessions/%s/terminate", sessionID);
        JSONObject credential = FileUtils.readJsonFile(Constants.DEFAULT_KOBITON_CREDENTIAL_PATH);
        given().relaxedHTTPSValidation()
                .auth().preemptive().basic(credential.get("username").toString(), credential.get("apiKey").toString())
                .when().post(requestUrl)
                .then().log().all()
                .statusCode(either(equalTo(200)).or(equalTo(400)));
    }

    private String getResponseText(Response response) {
        return response.body().asString();
    }

    private List<DeviceInfo> getDevicesOnline(String jsonStr) {
        Gson gson = new Gson();
        JsonElement element = gson.fromJson(jsonStr, JsonElement.class);
        JsonObject jsonObj = element.getAsJsonObject();
        JsonArray jsonArray = jsonObj.getAsJsonArray("favoriteDevices");
        ArrayList<DeviceInfo> deviceInfoList = new ArrayList<>();
        for (JsonElement device : jsonArray) {
            JsonObject deviceObj = device.getAsJsonObject();
            String deviceName = deviceObj.get("deviceName").getAsString();
            String platformName = deviceObj.get("platformName").getAsString();
            String platformVersion = deviceObj.get("platformVersion").getAsString();
            String udid = deviceObj.get("udid").getAsString();
            Boolean isCloud = deviceObj.get("isCloud").getAsBoolean();
            Boolean isMyOrg = deviceObj.get("isMyOrg").getAsBoolean();

            // JsonObject installedBrowsersObj = deviceObj.get("installedBrowsers").getAsJsonArray().get(0).getAsJsonObject()
            // String browserName = installedBrowsersObj.get("name").getAsString()
            String browserName = "";
            if (platformName.equals("iOS")) {
                browserName = "safari";
            } else {
                browserName = "chrome";
            }

            log.info("{} {} {} {}", deviceName, platformName, platformVersion, browserName);
            DeviceInfo deviceInfo = new DeviceInfo();
            deviceInfo.setDeviceName(deviceName);
            deviceInfo.setPlatformName(platformName);
            deviceInfo.setPlatformVersion(platformVersion);
            deviceInfo.setBrowserName(browserName);
            deviceInfo.setUdid(udid);
            deviceInfo.setCloud(isCloud);
            deviceInfo.setMyOrg(isMyOrg);
            deviceInfoList.add(deviceInfo);
        }
        return deviceInfoList;
    }

    private List<DeviceInfo> getAppleDevicesOnline() {
        List<DeviceInfo> appleList = new ArrayList<>();
        Response responseObject = this.buildApiRequest(true, null, false);
        String responseStr = this.getResponseText(responseObject);
        List<DeviceInfo> deviceInfoList = this.getDevicesOnline(responseStr);
        for (DeviceInfo deviceInfo : deviceInfoList) {
            if (deviceInfo.getPlatformName().equalsIgnoreCase(Constants.IOS)) {
                appleList.add(deviceInfo);
            }
        }
        return appleList;
    }

    private List<DeviceInfo> getAndroidDevicesOnline() {
        List<DeviceInfo> androidList = new ArrayList<>();
        Response responseObject = this.buildApiRequest(true, false, false);
        String responseStr = this.getResponseText(responseObject);
        List<DeviceInfo> deviceInfoList = this.getDevicesOnline(responseStr);
        for (DeviceInfo deviceInfo : deviceInfoList) {
            if (deviceInfo.getPlatformName().equalsIgnoreCase(Constants.ANDROID)) {
                androidList.add(deviceInfo);
            }
        }
        return androidList;
    }

    private List<DeviceInfo> sortListDevicesByMyOrg(List<DeviceInfo> devicesList) {
        devicesList.sort((o1, o2) -> Boolean.compare(o2.getMyOrg(), o1.getMyOrg()));
        return devicesList;
    }

    public DeviceInfo getKobitonDeviceInfo(String deviceType) {
        List<DeviceInfo> devicesOnline;
        if (deviceType.equalsIgnoreCase(Constants.IOS)) {
            devicesOnline = this.getAppleDevicesOnline();
        } else {
            devicesOnline = this.getAndroidDevicesOnline();
        }

        if (devicesOnline.isEmpty()) {
            log.info("No {} devices online!!!", deviceType);
            return null;
        } else {
            this.sortListDevicesByMyOrg(devicesOnline);
            return devicesOnline.get(0);
        }
    }
}
