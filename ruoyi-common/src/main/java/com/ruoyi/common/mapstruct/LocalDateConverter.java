package com.ruoyi.common.mapstruct;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * LocalDate与String类型转换工具类
 * 用于MapStruct对象映射时，处理LocalDate和字符串的相互转换
 *
 * @author haihuoshu
 */
@SuppressWarnings("unused")
public class LocalDateConverter {

    public static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 将LocalDate类型转换为指定格式的字符串
     *
     * @param source 待转换的LocalDate对象（可为null）
     * @return 转换后的字符串（yyyy-MM-dd），若source为null则返回null
     */
    public String toString(LocalDate source) {
        if (Objects.nonNull(source)) {
            return formatter.format(source);
        }
        return null;
    }

    /**
     * 将指定格式的字符串转换为LocalDate类型
     *
     * @param source 待转换的字符串（格式：yyyy-MM-dd，可为null/空）
     * @return 转换后的LocalDate对象，若source为null/空则返回null
     */
    public LocalDate toLocalDate(String source) {
        if (Objects.nonNull(source)) {
            return LocalDate.parse(source, formatter);
        }
        return null;
    }

}
