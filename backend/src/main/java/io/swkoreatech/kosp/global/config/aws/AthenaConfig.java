package io.swkoreatech.kosp.global.config.aws;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.athena.AthenaClient;

@Configuration
public class AthenaConfig {

    @Value("${aws.access-key:}")
    private String accessKey;

    @Value("${aws.secret-key:}")
    private String secretKey;

    @Value("${aws.region:ap-northeast-2}")
    private String region;

    @Bean
    public AthenaClient athenaClient() {
        if (accessKey.isEmpty() || secretKey.isEmpty()) {
            return AthenaClient.builder()
                .region(Region.of(region))
                .build();
        }
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        return AthenaClient.builder()
            .region(Region.of(region))
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .build();
    }
}
