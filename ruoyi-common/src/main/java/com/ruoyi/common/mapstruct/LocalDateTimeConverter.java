package com.ruoyi.common.mapstruct;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * LocalDateTime与String类型转换工具类
 * 用于MapStruct对象映射时，处理LocalDateTime和字符串的相互转换
 *
 * @author haihuoshu
 */
@SuppressWarnings("unused")
@Component
public class LocalDateTimeConverter {

    public static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 将LocalDateTime类型转换为指定格式的字符串
     *
     * @param source 待转换的LocalDateTime对象（可为null）
     * @return 转换后的字符串（yyyy-MM-dd HH:mm:ss），若source为null则返回null
     */
    public String toString(LocalDateTime source) {
        if (Objects.nonNull(source)) {
            return formatter.format(source);
        }
        return null;
    }

    /**
     * 将指定格式的字符串转换为LocalDateTime类型
     *
     * @param source 待转换的字符串（格式：yyyy-MM-dd HH:mm:ss，可为null/空）
     * @return 转换后的LocalDateTime对象，若source为null/空则返回null
     */
    public LocalDateTime toLocalDateTime(String source) {
        if (Objects.nonNull(source)) {
            return LocalDateTime.parse(source, formatter);
        }
        return null;
    }

}
