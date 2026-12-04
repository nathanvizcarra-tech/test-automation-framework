package com.example.automation.core.helper;

import org.apache.commons.codec.binary.Base32;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class OTPHelper {
    // Time interval (30 seconds)
    private final int TIME_STEP = 30;

    // Number of digits in the OTP
    private final int OTP_LENGTH = 6;

    public String generateTOTP(String base32Secret) throws NoSuchAlgorithmException, InvalidKeyException {
        // Decode the base32 secret into a byte array
        Base32 base32 = new Base32();
        byte[] secret = base32.decode(base32Secret);

        // Get the current Unix time (in seconds)
        long currentTime = System.currentTimeMillis() / 1000;

        // Calculate the number of time steps since the Unix epoch
        long timeCounter = currentTime / TIME_STEP;

        // Convert the time counter into a byte array (8 bytes)
        byte[] timeBytes = ByteBuffer.allocate(8).putLong(timeCounter).array();

        // Use HMAC-SHA1 to generate the OTP
        byte[] hmac = hmacSHA1(secret, timeBytes);

        // Dynamically truncate the HMAC to a 6-digit OTP
        return generateOTP(hmac);
    }

    // HMAC-SHA1 function
    private byte[] hmacSHA1(byte[] secret, byte[] timeBytes) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA1");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret, "HmacSHA1");
        mac.init(secretKeySpec);
        return mac.doFinal(timeBytes);
    }

    // Generate the OTP from the HMAC result (dynamic truncation)
    private String generateOTP(byte[] hmac) {
        // The last 4 bits of the result determine the offset for dynamic truncation
        int offset = hmac[hmac.length - 1] & 0x0F;

        // Extract a 4-byte section from the HMAC
        int binaryCode = ((hmac[offset] & 0x7f) << 24) | ((hmac[offset + 1] & 0xff) << 16)
                | ((hmac[offset + 2] & 0xff) << 8) | (hmac[offset + 3] & 0xff);

        // Truncate to the desired number of digits (6 in this case)
        int otp = binaryCode % (int) Math.pow(10, OTP_LENGTH);

        // Format the OTP to be exactly 6 digits long
        return String.format("%06d", otp);
    }
}
