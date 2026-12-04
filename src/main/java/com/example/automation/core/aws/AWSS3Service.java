package com.example.automation.core.aws;

import com.example.automation.core.helper.Constants;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * Base class for the S3 helpers.
 * <p>
 * Credentials and region come from the AWS SDK default chains, e.g. the
 * {@code AWS_ACCESS_KEY_ID}, {@code AWS_SECRET_ACCESS_KEY} and {@code AWS_REGION}
 * environment variables, or a local AWS profile. The bucket comes from {@code AWS_S3_BUCKET}.
 */
public class AWSS3Service {
	protected final String bucketName = Constants.BUCKET_NAME;
	protected S3Client s3Client;

	public AWSS3Service() {
		initS3Client();
	}

	protected void initS3Client() {
		if (s3Client == null) {
			s3Client = S3Client.create();
		}
	}
}
