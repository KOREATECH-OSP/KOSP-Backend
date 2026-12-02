package io.swkoreatech.kosp.common.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * 애플리케이션 예외 메시지 열거형.
 *
 * <p>사전 정의된 예외 메시지와 HTTP 상태 코드를 관리한다.
 * {@link GlobalException}과 함께 사용되어 일관된 에러 응답을 제공한다.</p>
 */
@Getter
public enum ExceptionMessage {

    DUPLICATION_NICKNAME("중복된 닉네임입니다.", HttpStatus.CONFLICT),
    AUTHENTICATION("잘못된 인증입니다.", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED("인증 정보가 없습니다.", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("권한이 없습니다.", HttpStatus.FORBIDDEN),
    USER_NOT_FOUND("유저를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    BOARD_NOT_FOUND("게시판을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ARTICLE_NOT_FOUND("게시글을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    RECRUITMENT_NOT_FOUND("모집 공고를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    BAD_REQUEST("잘못된 요청입니다.", HttpStatus.BAD_REQUEST),
    NEED_EMAIL("닉네임 또는 이메일 중 하나는 필수입니다.", HttpStatus.BAD_REQUEST),
    INVALID_TOKEN("유효하지 않은 토큰이거나 토큰이 없습니다.", HttpStatus.UNAUTHORIZED),
    USER_ALREADY_EXISTS("이미 존재하는 유저입니다.", HttpStatus.CONFLICT),
    CONFLICT("이미 존재하는 리소스입니다.", HttpStatus.CONFLICT),
    LAST_RESUME_CANNOT_BE_DELETED("이력서는 최소 1개 이상 유지해야 합니다.", HttpStatus.BAD_REQUEST),
    NOT_FOUND("리소스를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    CHALLENGE_NOT_FOUND("챌린지를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    INVALID_CHALLENGE_CONDITION("유효하지 않은 챌린지 조건식입니다.", HttpStatus.BAD_REQUEST),
    ALREADY_REPORTED("이미 신고한 게시글입니다.", HttpStatus.CONFLICT),
    SELF_REPORT_NOT_ALLOWED("본인의 게시글은 신고할 수 없습니다.", HttpStatus.BAD_REQUEST),
    SERVER_ERROR("서버 내부 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    ROLE_NOT_FOUND("권한을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    GITHUB_USER_NOT_FOUND("연동된 깃허브 계정이 없습니다.", HttpStatus.NOT_FOUND),
    GITHUB_USER_ALREADY_EXISTS("이미 가입된 깃허브 계정입니다.", HttpStatus.CONFLICT),
    GITHUB_CLIENT_REGISTRATION_ERROR(
        "깃허브 클라이언트 설정을 찾을 수 없습니다.", HttpStatus.INTERNAL_SERVER_ERROR
    ),
    EMAIL_SEND_FAILED("이메일 전송에 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    EMAIL_NOT_FOUND("이메일 인증 정보를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    INVALID_VERIFICATION_CODE("인증 코드가 일치하지 않습니다.", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_VERIFIED("이메일 인증이 완료되지 않았습니다.", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL_ADDRESS("유효하지 않는 이메일 주소입니다.", HttpStatus.BAD_REQUEST),
    TEAM_NOT_FOUND("소속된 팀을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    TEAM_ALREADY_JOINED("이미 팀에 소속된 사용자입니다.", HttpStatus.CONFLICT),
    INVITATION_EXPIRED("만료된 초대입니다.", HttpStatus.BAD_REQUEST),
    INVITE_REJECTED_TOO_MANY("초대가 3회 이상 거절되었습니다. 마지막 초대 후 24시간이 지나야 다시 초대할 수 있습니다.", HttpStatus.TOO_MANY_REQUESTS),
    LEADER_CANNOT_LEAVE("팀장은 탈퇴하거나 제명될 수 없습니다.", HttpStatus.BAD_REQUEST),
    APPLICATION_NOT_FOUND("지원 내역을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ALREADY_DECIDED("이미 처리된 지원입니다.", HttpStatus.CONFLICT),
    RECRUIT_CLOSED("마감된 모집 공고입니다.", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_POINTS("포인트가 부족합니다.", HttpStatus.BAD_REQUEST),
    INVALID_POINT_AMOUNT("포인트 금액이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    POINT_TRANSACTION_NOT_FOUND("포인트 거래 내역을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    INVALID_PARAMETER("잘못된 파라미터입니다.", HttpStatus.BAD_REQUEST),
    FILE_UPLOAD_FAILED("파일 업로드에 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_DELETE_FAILED("파일 삭제에 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_FILE_TYPE("허용되지 않는 파일 형식입니다. (png, jpg, jpeg, webp만 허용)", HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE("파일 크기가 너무 큽니다. (최대 5MB)", HttpStatus.BAD_REQUEST),

    // Title System
    TITLE_NOT_FOUND("칭호를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    USER_TITLE_NOT_FOUND("보유한 칭호를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    TITLE_ALREADY_GRANTED("이미 보유 중인 칭호입니다.", HttpStatus.CONFLICT),
    TITLE_NOT_GRANTED("해당 칭호를 보유하고 있지 않습니다.", HttpStatus.BAD_REQUEST),
    TITLE_REVOKED("이미 회수된 칭호입니다.", HttpStatus.BAD_REQUEST),
    TITLE_DISPLAY_FORBIDDEN("본인의 칭호만 대표로 설정할 수 있습니다.", HttpStatus.FORBIDDEN),

    // Terms System
    TERMS_NOT_FOUND("현재 유효한 약관을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    TERMS_VERSION_NOT_FOUND("해당 버전의 약관을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    TERMS_VERSION_AMBIGUOUS("같은 버전의 약관이 여러 종류에 존재해 특정할 수 없습니다.", HttpStatus.CONFLICT),
    TERMS_AGREEMENT_REQUIRED("약관 동의가 필요합니다.", HttpStatus.FORBIDDEN),
    TERMS_AGREEMENT_INCOMPLETE("현재 유효한 약관 전체에 동의해야 합니다.", HttpStatus.BAD_REQUEST),
    TERMS_NOT_ACTIVE("현재 유효하지 않은 약관입니다.", HttpStatus.BAD_REQUEST),

    // Organization System
    ORGANIZATION_NOT_FOUND("조직을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ORGANIZATION_ALREADY_REGISTERED("이미 등록된 조직입니다.", HttpStatus.CONFLICT),
    ORGANIZATION_OWNER_REQUIRED("조직 Owner만 등록할 수 있습니다.", HttpStatus.FORBIDDEN),
    ORGANIZATION_MEMBER_NOT_FOUND("조직 멤버를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ORGANIZATION_ADMIN_REQUIRED("조직 관리자(Owner 또는 Admin)만 수행할 수 있습니다.", HttpStatus.FORBIDDEN),
    CANNOT_CHANGE_OWNER_ROLE("GitHub Owner의 역할은 K-OSP에서 변경할 수 없습니다.", HttpStatus.BAD_REQUEST),
    ORGANIZATION_MEMBER_ALREADY_ADMIN("이미 관리자인 멤버입니다.", HttpStatus.CONFLICT),
    ORGANIZATION_MEMBER_NOT_ADMIN("관리자가 아닌 멤버입니다.", HttpStatus.BAD_REQUEST),
    ORGANIZATION_MEMBER_ALREADY_EXISTS("이미 조직에 속한 멤버입니다.", HttpStatus.CONFLICT),
    ORGANIZATION_REPO_NOT_FOUND("조직 저장소를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ORGANIZATION_POST_NOT_FOUND("조직 게시글을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ORGANIZATION_POST_COMMENT_NOT_FOUND("조직 게시글 댓글을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    GITHUB_REAUTH_REQUIRED("GitHub 재인증이 필요합니다. read:org 권한을 포함하여 다시 로그인해 주세요.", HttpStatus.FORBIDDEN),

    // Season Ranking System
    SEASON_NOT_FOUND("시즌을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ACTIVE_SEASON_NOT_FOUND("진행 중인 시즌이 없습니다.", HttpStatus.NOT_FOUND),
    SEASON_RANKING_NOT_FOUND("시즌 랭킹 정보를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    SEASON_PROJECT_NOT_FOUND("시즌 프로젝트를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    SEASON_PROJECT_ALREADY_CLOSED("이미 종료된 프로젝트입니다.", HttpStatus.BAD_REQUEST),
    SEASON_PROJECT_MEMBER_NOT_FOUND("프로젝트 참여자를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    SEASON_PROJECT_MEMBER_ALREADY_EXISTS("이미 등록된 프로젝트 참여자입니다.", HttpStatus.CONFLICT),
    SEASON_PROJECT_MEMBER_ALREADY_GRANTED("이미 점수가 지급된 참여자는 삭제할 수 없습니다.", HttpStatus.BAD_REQUEST),
    PROJECT_SCORE_CAP_EXCEEDED("프로젝트 점수 한도(30점)를 초과합니다.", HttpStatus.BAD_REQUEST),

    // CoffeeChat System
    COFFEE_CHAT_ROOM_NOT_FOUND("커피챗 방을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    COFFEE_CHAT_NOT_PARTICIPANT("커피챗 방의 참여자가 아닙니다.", HttpStatus.FORBIDDEN),
    COFFEE_CHAT_SELF_MESSAGE("자신에게 메시지를 보낼 수 없습니다.", HttpStatus.BAD_REQUEST),

    // Code Review System
    CODE_REVIEW_NOT_FOUND("코드 리뷰를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    CODE_REVIEW_NOT_OWNER("코드 리뷰 작성자가 아닙니다.", HttpStatus.FORBIDDEN),

    ;

    private final String message;
    private final HttpStatus status;

    ExceptionMessage(String message, HttpStatus status) {
        this.message = message;
        this.status = status;
    }
}
