-- ============================================
-- Terms Multi-Type (이용약관 + 개인정보 수집·이용 동의)
-- ============================================

-- 1. 약관 종류(type), 화면 제목(title) 컬럼 추가. 기존 행은 이용약관으로 채운다
ALTER TABLE terms ADD COLUMN type VARCHAR(20);
ALTER TABLE terms ADD COLUMN title VARCHAR(200);

UPDATE terms
SET type  = 'SERVICE',
    title = '서비스 이용약관';

ALTER TABLE terms ALTER COLUMN type SET NOT NULL;
ALTER TABLE terms ALTER COLUMN title SET NOT NULL;

-- 2. 버전 유일성은 약관 종류별로 보장한다
ALTER TABLE terms DROP CONSTRAINT uc_terms_version;
ALTER TABLE terms ADD CONSTRAINT uc_terms_type_version UNIQUE (type, version);

-- 3. 활성 약관은 종류별로 1개만 존재하도록 DB에서 보장한다
DROP INDEX idx_terms_is_active;
CREATE UNIQUE INDEX uidx_terms_active_type ON terms (type) WHERE is_active = TRUE;

-- 4. 개인정보 수집·이용 동의 1.0
INSERT INTO terms (created_at, updated_at, type, version, title, content, is_active)
VALUES (
    NOW(),
    NOW(),
    'PRIVACY',
    '1.0',
    '개인정보 수집·이용 동의',
    '개인정보 수집·이용 동의

한국기술교육대학교 소프트웨어중심대학사업단(이하 "운영자")은 오픈소스 포탈(이하 "사이트") 서비스 제공을 위하여 아래와 같이 개인정보를 수집·이용합니다.

1. 수집 항목
  가. GitHub 계정 정보: 아이디, 프로필, 공개 저장소 활동 내역, 소속 조직 정보
  나. 학교 이메일
  다. 이용자가 직접 입력한 정보: 이력서(학력·경력·자격증 등), 학습자료

2. 이용 목적
  가. 포털 서비스 제공
  나. 개발 활동 기록 관리
  다. 랭킹 산정

3. 공개 항목
  가. 랭킹 시스템을 통해 이용자의 이름, GitHub 활동내역, 칭호가 사이트의 다른 이용자에게 공개됩니다.
  나. 이용자가 공개로 설정한 이력서 및 학습자료가 사이트의 다른 이용자에게 공개됩니다.

4. 보유 및 이용 기간
  회원 탈퇴 시까지 보유·이용합니다.

5. 동의를 거부할 권리
  이용자는 개인정보 수집·이용에 대한 동의를 거부할 수 있습니다. 다만 본 동의는 서비스 이용을 위한 필수 사항이므로, 동의하지 않으면 서비스를 이용할 수 없습니다.

※ 한국기술교육대학교 개인정보처리방침은 별도 링크를 참조하시기 바랍니다.',
    TRUE
);
