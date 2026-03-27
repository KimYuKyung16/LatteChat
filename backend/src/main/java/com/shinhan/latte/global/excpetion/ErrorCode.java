package com.shinhan.latte.global.excpetion;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    // Auth
    UNAUTHORIZED(401, "인증 정보가 누락되거나 잘못되었습니다."),
    ACCESS_DENIED(403, "접근 권한이 없습니다."),
    INVALID_SIGNATURE(401, "잘못된 JWT 서명입니다."),
    EXPIRED_ACCESS_TOKEN(401, "만료된 엑세스 토큰입니다."),
    INVALID_TOKEN(400, "잘못된 토큰입니다."),
    UNSUPPORTED_TOKEN(400, "지원하지 않는 토큰입니다."),
    EMPTY_CLAIMS(400, "JWT 클레임이 비어있습니다."),
    LOGIN_FAIL(401, "로그인에 실패하였습니다."),

    INVALID_REQUEST(400, "잘못된 요청입니다."),

    // Member
    MEMBER_NOT_FOUND(404, "멤버를 찾을 수 없습니다."),
    MEMBER_ALREADY_EXISTS(409, "해당 이메일을 가진 멤버가 존재합니다."),
    PASSWORD_MISMATCH(400, "비밀번호가 일치하지 않습니다."),
    INVALID_USER_TYPE(404,"유효하지 않은 멤버 형식입니다."),

    // Junior
    JUNIOR_NOT_FOUND(404, "후배를 찾을 수 없습니다."),
    JUNIOR_ALREADY_EXIST(409, "해당 아이디로 가입한 유저가 이미 존재합니다."),

    // Senior
    SENIOR_NOT_FOUND(404, "선배를 찾을 수 없습니다."),
    SENIOR_ALREADY_EXIST(409, "해당 아이디로 가입한 유저가 이미 존재합니다."),
    SENIOR_ALREADY_ADOPTED(409, "이미 채택한 회원입니다."),

    // Chat
    CHATROOM_NOT_FOUND(404, "채팅방을 찾을 수 없습니다"),

    // Category
    CATEGORY_NOT_FOUND(404, "카테고리를 찾을 수 없습니다."),
    // Answer
    ANSWER_NOT_FOUND(404,"답변을 찾을 수 없습니다."),
    ANSWER_IS_NULL(400, "작성된 답변이 없습니다."),
    CANNOT_MODIFY_ANSWER(409, "수정할 수 없는 답변입니다."),
    ANSWER_NOT_BELONG_TO_LETTER(409, "해당 사연에 속하는 답변을 찾을 수 없습니다."),
    ANSWER_ALREADY_SENT(409, "답변을 이미 전송했습니다."),
    MAX_LETTER_LIMIT_EXCEEDED(409,"받아올 수 있는 사연의 갯수를 초과하였습니다."),
    // Letter
    LETTER_NOT_FOUND(404, "사연을 찾을 수 없습니다."),
    LETTER_CANNOT_MODIFY(409,"수정할 수 없는 사연입니다."),
    CANNOT_RECEIVE_LETTER(409,"받을 수 있는 사연 갯수는 최대 5개 입니다."),
    CANNOT_ASSIGN_LETTER(409, "배정할 수 있는 중장년이 없습니다."),
    ALREADY_LIKED(409,"이미 공감을 누른 사연입니다."),
    ALREADY_PICK_LETTER(409,"이미 선택한 사연입니다."),
    MAX_ANSWER_LIMIT_REACHED(409,"이미 답변이 완료된 사연입니다."),

    // Comment
    COMMENT_NOT_FOUND(404, "댓글을 찾을 수 없습니다."),

    // Image
    FAIL_IMAGE_GENERATION(404,"이미지 생성에 실패했습니다."),
    FILE_UPLOAD_FAIL(404,"파일 업로드에 실패했습니다."),

    // Redis
    LOCK_ACQUISITION_FAILED(404, "분산락 획득에 실패했습니다.");
    ;

    private final int status;
    private final String message;
}
