package com.ruoyi.common.annotation;

import java.lang.annotation.*;

/**
 * Excel 导入模板单元格提示/下拉注解
 * <p>
 * 生成导入模板时，在对应列的数据区域设置输入提示信息或下拉选项。
 *
 * @author ruoyi
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExcelPrompt {

    /**
     * 提示内容
     */
    String prompt() default "";

    /**
     * 固定下拉选项
     */
    String[] combo() default {};

    /**
     * 是否从字典读取下拉选项
     */
    boolean comboReadDict() default false;

    /**
     * 下拉选项使用的字典类别（comboReadDict 为 true 时生效）
     */
    String dictCategory() default "";

}
