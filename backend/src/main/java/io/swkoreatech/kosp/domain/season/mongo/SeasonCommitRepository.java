package io.swkoreatech.kosp.domain.season.mongo;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * 시즌 커밋 점수 계산용 MongoDB 리포지토리.
 *
 * <p>harvester가 수집한 {@code github_commits} 컬렉션을 읽기 전용으로 조회한다.</p>
 */
public interface SeasonCommitRepository extends MongoRepository<SeasonCommitDocument, String> {

    /**
     * 특정 사용자의 기간 내 커밋 목록을 조회한다 (레포별 상세 조회용).
     */
    List<SeasonCommitDocument> findByUserIdAndAuthoredAtBetween(Long userId, Instant start, Instant end);

    /**
     * 기간 내 userId별 커밋 수를 한 번에 집계한다 (목록 조회용).
     * userId 조건을 먼저 걸어 기존 user_repo_idx 인덱스를 활용한다.
     */
    @Aggregation(pipeline = {
        "{ $match: { userId: { $in: ?0 }, authoredAt: { $gte: ?1, $lt: ?2 } } }",
        "{ $group: { _id: '$userId', count: { $sum: 1 } } }"
    })
    List<UserCommitCount> countCommitsPerUserBetween(List<Long> userIds, Instant start, Instant end);

    record UserCommitCount(Long _id, long count) {}
}
