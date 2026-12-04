package com.example.automation.core.aws;

import com.example.automation.core.helper.LogHelper;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

public class AWSS3DeleteFile extends AWSS3Service {

	/**
	 * Deletes {@code <bucket>/<pathFolder>/<fileName>}.
	 */
	public void deleteFile(String pathFolder, String fileName) {
		String key = pathFolder + "/" + fileName;
		try {
			s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucketName).key(key).build());
		} catch (SdkException e) {
			LogHelper.getInstance().fail("Failed to delete s3://" + bucketName + "/" + key + ": " + e.getMessage());
		}
	}
}
