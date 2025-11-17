package com.riveting.common.result;

import lombok.Getter;

/**
 * 返回状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    
    PARAM_ERROR(400, "参数错误"),
    PARAM_MISSING(4001, "缺少必要参数"),
    PARAM_TYPE_ERROR(4002, "参数类型错误"),
    
    BUSINESS_ERROR(5000, "业务处理异常"),
    
    PROCESS_CARD_NOT_FOUND(5001, "工艺卡不存在"),
    PROCESS_CARD_LOCKED(5002, "工艺卡已被锁定"),
    PROCESS_CARD_APPROVED(5003, "工艺卡已审批，无法修改"),
    
    ITP_PLAN_NOT_FOUND(5101, "ITP计划不存在"),
    ITP_PLAN_LOCKED(5102, "ITP计划已被锁定"),
    ITP_PLAN_APPROVED(5103, "ITP计划已审批，无法修改"),
    
    PRODUCTION_TASK_NOT_FOUND(5201, "生产任务不存在"),
    PRODUCTION_TASK_STARTED(5202, "生产任务已开始，无法修改"),
    PRODUCTION_TASK_COMPLETED(5203, "生产任务已完成"),
    
    APPROVAL_FLOW_ERROR(5301, "审批流程错误"),
    APPROVAL_PERMISSION_DENIED(5302, "无审批权限"),
    
    PUBLISH_CHECK_FAILED(5401, "发布前检查未通过"),
    PUBLISH_ALREADY_PUBLISHED(5402, "已发布，无法重复发布"),
    
    SYSTEM_ERROR(9999, "系统异常");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
