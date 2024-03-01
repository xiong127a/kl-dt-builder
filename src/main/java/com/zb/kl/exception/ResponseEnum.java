package com.zb.kl.exception;

/**
 * @author: guo hao
 * @date: 2024/1/10 17:19
 * @description: api response enum
 */
public enum ResponseEnum {

    /**
     * 全局
     */
    SUCCESS(0, "successful!", "请求成功！"),
    FAILED(1, "failure!", "请求失败！"),
    LIST(2, "Exception in obtaining data list!", "获取数据列表异常！"),
    GET(3, "Exception in obtaining data info!", "获取数据详情异常！"),
    ADD(4, "Exception in adding data!", "新增数据异常！"),
    DELETE(5, "Exception in deleting data!", "删除数据异常！"),
    UPDATE(6, "Exception in updating data!", "更新数据异常！"),
    PARSE_ERROR(7, "Exception in parsing data!", "解析数据异常！"),
    DOWNLOAD_ERROR(8, "Exception in downloading file!", "文件下载异常！"),

    DATA_DOES_NOT_EXIST(1000, "The data {0} does not exist!", "数据[{0}]不存在！"),

    DATA_INVALID(50017, "Data {0} is invalid!", "数据[{0}]无效！"),
    REQUEST_PARAMETER_INVALID(10001, "Request parameter {0} is invalid!", "请求参数[{0}]无效！"),
    CURRENT_USER_NO_PERMISSIONS(30001, "The current user {0} does not have operation permissions!", "当前用户[{0}]无操作权限！")

    ;

    private final Integer code;

    private final String enMsg;

    private final String zhMsg;

    ResponseEnum(Integer code, String enMsg, String zhMsg) {
        this.code = code;
        this.enMsg = enMsg;
        this.zhMsg = zhMsg;
    }

    public Integer getCode() {
        return code;
    }

    public String getEnMsg() {
        return enMsg;
    }

    public String getZhMsg() {
        return zhMsg;
    }
}
