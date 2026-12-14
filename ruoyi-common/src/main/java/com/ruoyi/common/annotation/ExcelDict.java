package com.ruoyi.common.annotation;

import java.lang.annotation.*;

/**
 * Excel 字典翻译注解
 * <p>
 * 导出时将字典值翻译为字典标签，导入时将字典标签反向还原为字典值。
 *
 * @author ruoyi
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExcelDict {

    /**
     * 字典类别（如 sys_user_sex）
     */
    String dictCategory();

    /**
     * 多值分隔符
     */
    String separator() default ",";

}
