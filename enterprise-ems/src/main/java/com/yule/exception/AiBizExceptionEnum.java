package com.yule.exception;

import lombok.Getter;

@Getter
public enum AiBizExceptionEnum {

    INPUT_INVALID(1001, "输入内容不合法，请检查后重新输入"),
    INPUT_EMPTY(1002, "输入内容不能为空"),

    DATABASE_ERROR(2001, "数据库操作失败，请稍后重试"),
    DATABASE_DUPLICATE(2002, "数据已存在，无法重复添加"),

    AI_API_ERROR(3001, "AI服务暂时不可用，请稍后再试"),
    AI_API_TIMEOUT(3002, "AI服务响应超时，请稍后再试"),
    AI_PARSE_ERROR(3003, "AI响应解析失败，请稍后再试"),

    BIZ_QUERY_ERROR(4001, "查询失败，请检查查询条件"),
    BIZ_ADD_ERROR(4002, "添加失败，请检查输入信息"),
    BIZ_UPDATE_ERROR(4003, "修改失败，请检查输入信息"),
    BIZ_DELETE_ERROR(4004, "删除失败，请确认操作对象"),

    UNKNOWN_ERROR(9999, "系统繁忙，请稍后再试");

    private final Integer code;
    private final String message;

    AiBizExceptionEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
