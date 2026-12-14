package com.ruoyi.common.core.domain;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.constant.HttpStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Schema(description = "响应体")
@Data
public class R<T> implements Serializable {

    @Schema(description = "状态码")
    private int code;

    @Schema(description = "提示消息")
    private String message;

    @Schema(description = "数据")
    private T data;

    @Schema(description = "总条数")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long total;

    /**
     * 扩展字段（兼容原 AjaxResult.put 用法，序列化时平铺到响应体顶层）
     */
    @Schema(hidden = true)
    private Map<String, Object> extra;

    public static R<Void> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        return ok(data, null);
    }

    public static <T> R<T> ok(T data, Long total) {
        return ok(data, total, "操作成功");
    }

    public static <T> R<T> ok(T data, Long total, String message) {
        R<T> r = new R<>();
        r.setCode(HttpStatus.SUCCESS);
        r.setMessage(message);
        r.setData(data);
        r.setTotal(total);
        return r;
    }

    @SuppressWarnings("unused")
    public static R<Void> fail() {
        return fail("操作失败");
    }

    public static R<Void> fail(String message) {
        R<Void> r = new R<>();
        r.setCode(HttpStatus.ERROR);
        r.setMessage(message);
        return r;
    }

    public static R<Void> fail(int code, String message) {
        R<Void> r = new R<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }

    public static <T> R<T> fail(T data, String message) {
        R<T> r = new R<>();
        r.setCode(HttpStatus.ERROR);
        r.setMessage(message);
        r.setData(data);
        return r;
    }

    /**
     * 兼容原 AjaxResult 的 msg 字段，同时保留 message 字段
     */
    @Schema(hidden = true)
    @JsonProperty("msg")
    public String getMsg() {
        return message;
    }

    /**
     * 将扩展字段平铺序列化到响应体顶层
     */
    @JsonAnyGetter
    @Schema(hidden = true)
    public Map<String, Object> getExtra() {
        return extra == null ? Collections.emptyMap() : extra;
    }

    /**
     * 链式扩展字段，兼容原 AjaxResult.put 用法
     */
    public R<T> put(String key, Object value) {
        if (extra == null) {
            extra = new LinkedHashMap<>();
        }
        extra.put(key, value);
        return this;
    }

}
