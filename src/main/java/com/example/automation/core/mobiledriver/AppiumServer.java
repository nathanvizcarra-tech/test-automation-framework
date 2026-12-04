package com.example.automation.core.mobiledriver;

import com.example.automation.core.common.CommonActions;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.FileUtils;
import com.example.automation.core.helper.LogHelper;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.json.simple.JSONObject;
import org.slf4j.Logger;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;

public class AppiumServer {

    private static final String RUN_MODE = Constants.getInstance().getRunmode();
    private static int retryStartServer = 3;
    private static int timeout = 200000;
    private static AppiumDriverLocalService service;

    private static final Logger logger = LogHelper.getLogger();

    private AppiumServer() {
    }

    public static void startAppiumServer() {
        try {
            if (!RUN_MODE.equalsIgnoreCase(Constants.KOBITON)) {
                for (int i = 0; i < retryStartServer; i++) {
                    startServerByCmd();
                    boolean isStarted = checkIfServerIsRunning(Constants.DEFAULT_APPIUM_SERVER, Constants.DEFAULT_APPIUM_PORT, timeout);
                    if (isStarted) {
                        break;
                    } else {
                        CommonActions.holdOn(Constants.TIMEOUT_1S);
                    }
                }
            }
        } catch (InterruptedException e) {
            logger.error("InterruptedException happens. Please check again!.");
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            logger.error("IOException happens. Please check again!.");
            Thread.currentThread().interrupt();
        }
    }

    private static void startServerByCmd() throws IOException {
        String filePath;
        String appiumUrl = "appium -a " + Constants.DEFAULT_APPIUM_SERVER + " -p " + Constants.DEFAULT_APPIUM_PORT;

        if (System.getProperty("os.name").toLowerCase().contains("mac")) {
            filePath = "//usr//local//bin//appium.sh";

            FileWriter fileWriter = new FileWriter(filePath);
            try (BufferedWriter bufferWriter = new BufferedWriter(fileWriter)) {
                bufferWriter.write(appiumUrl);
            }

            Runtime.getRuntime().exec("chmod u+x " + filePath);
            Runtime.getRuntime().exec("/usr/bin/open -a Terminal " + filePath);
        } else if (System.getProperty("os.name").toLowerCase().contains("window")) {
            Runtime.getRuntime().exec("cmd /c start cmd.exe /K \"" + appiumUrl);
        } else {
            logger.error("Unsupported OS! Only support MacOS and WindowOS");
        }
        logger.info("Appium Server is started!");
    }

    public static synchronized void startAppiumLocalService() {
        if (service != null && service.isRunning()) {
            return; // already started for an earlier <test> in this run
        }
        if (!RUN_MODE.equalsIgnoreCase(Constants.KOBITON)) {
            //Build the Appium service
            AppiumServiceBuilder builder = new AppiumServiceBuilder();
            builder.withIPAddress(Constants.DEFAULT_APPIUM_SERVER);
            builder.usingPort(Constants.DEFAULT_APPIUM_PORT);
            //builder.withCapabilities(MobileCapabilities.setIOSNativeAppCap())
            builder.withArgument(GeneralServerFlag.SESSION_OVERRIDE);
            builder.withArgument(GeneralServerFlag.LOG_LEVEL, "error");
            builder.withLogFile(new File(System.getProperty("user.dir"), "appium.log"));
            builder.withArgument(() -> "--allow-insecure", "chromedriver_autodownload");

            //Start the server with the builder
            service = AppiumDriverLocalService.buildService(builder);
            service.start();
        }
    }

    public static void quitAppiumLocalService() {
        if (service != null) {
            service.stop();
        }
    }

    private static boolean checkIfServerIsRunning(String serverUrl, int serverPort, int timeout) throws InterruptedException, IOException {
        boolean isServerRunning = false;
        for (int i = 0; i <= timeout; i = i + 1000) {
            SocketAddress socketAddress = new InetSocketAddress(serverUrl, serverPort);
            try (Socket socket = new Socket()) {
                logger.info("Starting... serverUrl: {} , serverPort: {}", serverUrl, serverPort);
                socket.connect(socketAddress, 2000);
                socket.close();
                isServerRunning = true;
                logger.info("Appium server started successfully");
                break;
            } catch (SocketTimeoutException e) {
                logger.info("SocketTimeoutException: {}.{} - {}", serverUrl, serverPort, e.getMessage());
                Thread.sleep(1000);
            } catch (IOException e) {
                logger.info("IOException - Unable to connect to : {}.{} - {}", serverUrl, serverPort, e.getMessage());
                Thread.sleep(1000);
            }
        }
        return isServerRunning;
    }

    public static String getServerUrl() {
        if (RUN_MODE != null && RUN_MODE.equalsIgnoreCase(Constants.KOBITON)) {
            JSONObject credential = FileUtils.readJsonFile(Constants.DEFAULT_KOBITON_CREDENTIAL_PATH);
            return credential.get("serverUrl").toString();
        } else {
            return "http://" + Constants.DEFAULT_APPIUM_SERVER + ":" + Constants.DEFAULT_APPIUM_PORT + Constants.DEFAULT_APPIUM_SERVER_URI;
        }
    }

}
