package io.swkoreatech.kosp.domain.analytics.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import io.swkoreatech.kosp.domain.analytics.model.AnalyticsExportJob;

public interface AnalyticsExportJobRepository extends JpaRepository<AnalyticsExportJob, LocalDate> {

    List<AnalyticsExportJob> findAllByStatus(String status);

    // S3 export 성공 확인된 날짜들 중 cutoff 이전인 것 조회 (DB 정리용)
    List<AnalyticsExportJob> findAllByStatusAndVisitDateBefore(String status, LocalDate cutoff);
}
