package io.swkoreatech.kosp.domain.analytics.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.swkoreatech.kosp.domain.analytics.model.AnalyticsExportJob;
import io.swkoreatech.kosp.domain.analytics.model.UserDailyVisit;
import io.swkoreatech.kosp.domain.analytics.repository.AnalyticsExportJobRepository;
import io.swkoreatech.kosp.domain.analytics.repository.UserDailyVisitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * 접속 통계 S3 내보내기 서비스.
 *
 * <p>특정 날짜의 user_daily_visits를 JSONL로 직렬화하고 GZIP 압축 후
 * S3에 업로드한다. 같은 날짜를 재실행하면 동일 키에 덮어쓰므로 멱등성이 보장된다.
 * user_id는 HMAC-SHA256 가명 식별자(visitor_key)로 변환하여 원본 ID를 S3에 저장하지 않는다.</p>
 *
 * <p>S3 경로: {@code analytics/visitors/visit_date=YYYY-MM-DD/part-0001.jsonl.gz}</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsExportService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    @Value("${analytics.s3.bucket}")
    private String bucket;

    @Value("${analytics.hmac-secret}")
    private String hmacSecret;

    private final S3Client s3Client;
    private final UserDailyVisitRepository userDailyVisitRepository;
    private final AnalyticsExportJobRepository analyticsExportJobRepository;

    /**
     * 지정된 날짜의 방문자 데이터를 S3에 내보낸다.
     * 성공 시 analytics_export_jobs를 SUCCESS, 실패 시 FAILED로 기록한다.
     *
     * @param visitDate 내보낼 날짜 (KST)
     */
    @Transactional
    public void export(LocalDate visitDate) {
        AnalyticsExportJob job = analyticsExportJobRepository.findById(visitDate)
            .orElseGet(() -> AnalyticsExportJob.pending(visitDate));
        job.resetToPending();
        analyticsExportJobRepository.save(job);

        try {
            List<UserDailyVisit> visits = userDailyVisitRepository.findAllById_VisitDate(visitDate);
            byte[] compressed = buildCompressedJsonl(visits);

            String s3Key = String.format("analytics/visitors/visit_date=%s/part-0001.jsonl.gz", visitDate);
            uploadToS3(s3Key, compressed);

            job.markSuccess();
            analyticsExportJobRepository.save(job);
            log.info("[Analytics Export] date={} visitors={} 업로드 완료", visitDate, visits.size());

        } catch (Exception e) {
            job.markFailed(e.getMessage());
            analyticsExportJobRepository.save(job);
            log.error("[Analytics Export] date={} 실패: {}", visitDate, e.getMessage(), e);
        }
    }

    private byte[] buildCompressedJsonl(List<UserDailyVisit> visits) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            for (UserDailyVisit visit : visits) {
                String visitorKey = computeHmac(visit.getId().getUserId());
                String line = "{\"visitor_key\":\"" + visitorKey + "\","
                    + "\"first_seen_at_utc\":\"" + visit.getFirstSeenAtUtc() + "\"}\n";
                gzip.write(line.getBytes(StandardCharsets.UTF_8));
            }
        }
        return baos.toByteArray();
    }

    private void uploadToS3(String s3Key, byte[] data) {
        PutObjectRequest request = PutObjectRequest.builder()
            .bucket(bucket)
            .key(s3Key)
            .contentType("application/x-ndjson")
            .contentEncoding("gzip")
            .contentLength((long) data.length)
            .build();
        s3Client.putObject(request, RequestBody.fromBytes(data));
    }

    private String computeHmac(Long userId) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] hash = mac.doFinal(String.valueOf(userId).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC-SHA256 계산 실패", e);
        }
    }
}
