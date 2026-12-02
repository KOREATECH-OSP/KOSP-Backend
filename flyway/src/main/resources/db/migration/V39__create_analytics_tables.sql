-- 로그인 기준 고유 방문자 기록 테이블
-- (user_id, visit_date) 복합 PK로 하루 중복 로그인 자동 방지
CREATE TABLE user_daily_visits (
    user_id          BIGINT  NOT NULL,
    visit_date       DATE    NOT NULL,
    first_seen_at_utc TIMESTAMP NOT NULL,
    CONSTRAINT pk_user_daily_visits PRIMARY KEY (user_id, visit_date)
);

CREATE INDEX idx_user_daily_visits_date ON user_daily_visits (visit_date);

-- 접속 통계 조회 권한 등록
INSERT INTO permission (name, description, created_at, updated_at)
VALUES ('admin:analytics:read', '접속 통계 조회', NOW(), NOW())
ON CONFLICT (name) DO NOTHING;

INSERT INTO policy_permission (policy_id, permission_id)
SELECT p.id, perm.id
FROM policy p
         CROSS JOIN permission perm
WHERE p.name = 'AdminPolicy'
  AND perm.name = 'admin:analytics:read'
ON CONFLICT DO NOTHING;

-- S3 일별 내보내기 이력 테이블
CREATE TABLE analytics_export_jobs (
    visit_date       DATE         NOT NULL,
    status           VARCHAR(10)  NOT NULL DEFAULT 'PENDING',
    attempt_count    INT          NOT NULL DEFAULT 0,
    last_error       TEXT,
    exported_at_utc  TIMESTAMP,
    CONSTRAINT pk_analytics_export_jobs PRIMARY KEY (visit_date)
);
