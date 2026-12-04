package com.example.automation.core.entity;

public class DeviceInfo {
	private String deviceName;
	private String platformName;
	private String platformVersion;
	private String browserName;
	private String udid;
	private Boolean isCloud;
	private Boolean isMyOrg;

	public String getDeviceName() {
		return deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getPlatformName() {
		return platformName;
	}

	public void setPlatformName(String platformName) {
		this.platformName = platformName;
	}

	public String getPlatformVersion() {
		return platformVersion;
	}

	public void setPlatformVersion(String platformVersion) {
		this.platformVersion = platformVersion;
	}

	public String getBrowserName() {
		return browserName;
	}

	public void setBrowserName(String browserName) {
		this.browserName = browserName;
	}

	public String getUdid() {
		return udid;
	}

	public void setUdid(String udid) {
		this.udid = udid;
	}

	public Boolean getCloud() {
		return isCloud;
	}

	public void setCloud(Boolean cloud) {
		isCloud = cloud;
	}

	public Boolean getMyOrg() {
		return isMyOrg;
	}

	public void setMyOrg(Boolean myOrg) {
		isMyOrg = myOrg;
	}
}
