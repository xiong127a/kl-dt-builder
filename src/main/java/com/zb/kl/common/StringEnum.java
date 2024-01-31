package com.zb.kl.common;

/**
 * @author: guo hao
 * @date: 2024/1/31 9:37
 * @description: string enum
 */
public enum StringEnum {

    SIGN_0("/", "斜杠"),
    SIGN_1("?", "问号")

    ;

    private final String code;

    private final String name;

    StringEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
