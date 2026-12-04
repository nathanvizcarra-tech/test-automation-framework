package com.example.automation.core.aws;

import com.example.automation.core.helper.LogHelper;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.util.Map;

public class AWSS3UploadFile extends AWSS3Service {

	private static final LogHelper logger = LogHelper.getInstance();

	/**
	 * Uploads a local file to {@code <bucket>/<pathFolder>/<file name>}.
	 *
	 * @param pathFolder the S3 "folder" (key prefix)
	 * @param fileName   path of the local file to upload
	 */
	public void uploadFile(String pathFolder, String fileName) {
		File file = new File(fileName);
		String key = pathFolder + "/" + file.getName();
		try {
			PutObjectRequest request = PutObjectRequest.builder()
					.bucket(bucketName)
					.key(key)
					.metadata(Map.of("title", "automation-report"))
					.build();
			s3Client.putObject(request, RequestBody.fromFile(file));
			logger.info("File {} is uploaded successfully to s3://{}/{}", fileName, bucketName, key);
		} catch (SdkException e) {
			logger.fail("Failed to upload " + fileName + " to S3: " + e.getMessage());
		}
	}
}
