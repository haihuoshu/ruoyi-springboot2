package com.ruoyi.system.utils;

import com.ruoyi.common.utils.poi.ExcelDictTranslator;
import org.springframework.stereotype.Component;

/**
 * Excel 字典翻译实现
 * <p>
 * 将 ruoyi-system 的字典缓存能力适配为 ruoyi-common 的 Excel 字典扩展接口，
 * 避免 ExcelUtil 直接依赖业务模块。
 *
 * @author ruoyi
 */
@Component
public class SysDictExcelTranslator implements ExcelDictTranslator {

    @Override
    public String toLabel(String dictCategory, String dictValue, String separator) {
        return DictUtils.getDictLabel(dictCategory, dictValue, separator);
    }

    @Override
    public String toValue(String dictCategory, String dictLabel, String separator) {
        return DictUtils.getDictValue(dictCategory, dictLabel, separator);
    }

    @Override
    public String getLabels(String dictCategory) {
        return DictUtils.getDictLabels(dictCategory);
    }
}
