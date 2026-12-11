package io.swkoreatech.kosp.domain.analytics.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.swkoreatech.kosp.domain.analytics.model.UserDailyVisit;
import io.swkoreatech.kosp.domain.analytics.model.UserDailyVisitId;

public interface UserDailyVisitRepository extends JpaRepository<UserDailyVisit, UserDailyVisitId> {

    // 하루 중복 로그인 무시 UPSERT (PostgreSQL)
    @Modifying
    @Query(value = """
        INSERT INTO user_daily_visits (user_id, visit_date, first_seen_at_utc)
        VALUES (:userId, :visitDate, now())
        ON CONFLICT (user_id, visit_date) DO NOTHING
        """, nativeQuery = true)
    void upsertVisit(@Param("userId") Long userId, @Param("visitDate") LocalDate visitDate);

    // 특정 날짜 DAU
    @Query("SELECT COUNT(DISTINCT v.id.userId) FROM UserDailyVisit v WHERE v.id.visitDate = :date")
    long countDau(@Param("date") LocalDate date);

    // 특정 월 MAU (월 전체 user_id 중복 제거)
    @Query("""
        SELECT COUNT(DISTINCT v.id.userId) FROM UserDailyVisit v
        WHERE v.id.visitDate >= :from AND v.id.visitDate <= :to
        """)
    long countMau(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // 날짜 범위 DAU 목록 (그래프용)
    @Query(value = """
        SELECT v.visit_date, COUNT(DISTINCT v.user_id) AS dau
        FROM user_daily_visits v
        WHERE v.visit_date BETWEEN :from AND :to
        GROUP BY v.visit_date
        ORDER BY v.visit_date
        """, nativeQuery = true)
    List<Object[]> findDailyDauBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // 날짜 범위 월별 MAU 목록 (그래프용)
    @Query(value = """
        SELECT DATE_TRUNC('month', v.visit_date)::DATE AS month, COUNT(DISTINCT v.user_id) AS mau
        FROM user_daily_visits v
        WHERE v.visit_date >= :from AND v.visit_date <= :to
        GROUP BY DATE_TRUNC('month', v.visit_date)
        ORDER BY month
        """, nativeQuery = true)
    List<Object[]> findMonthlyMauBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // S3 내보내기용: 특정 날짜 방문 목록 전체 조회
    List<UserDailyVisit> findAllById_VisitDate(LocalDate visitDate);

    // DB 정리용: S3 내보내기 완료 날짜의 방문 기록 삭제
    @Modifying
    @Query("DELETE FROM UserDailyVisit v WHERE v.id.visitDate IN :dates")
    int deleteAllByVisitDateIn(@Param("dates") List<LocalDate> dates);
}
