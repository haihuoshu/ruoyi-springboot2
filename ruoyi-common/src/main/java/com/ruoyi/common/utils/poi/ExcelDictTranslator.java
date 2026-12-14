package com.ruoyi.common.utils.poi;

/**
 * Excel 字典翻译扩展接口
 * <p>
 * ExcelUtil 位于 ruoyi-common，不能直接依赖 ruoyi-system 的字典实现。
 * 该接口提供字典标签/值转换能力，由业务模块（ruoyi-system）提供实现，
 * ExcelUtil 在导出、导入和导入模板生成时通过 SpringUtils 在运行期获取实现。
 *
 * @author ruoyi
 */
public interface ExcelDictTranslator {

    /**
     * 将字典值翻译为字典标签
     *
     * @param dictCategory 字典类别
     * @param dictValue    字典值，支持多值以 separator 分隔
     * @param separator    多值分隔符
     * @return 字典标签；未找到字典或值为空时返回空字符串
     */
    String toLabel(String dictCategory, String dictValue, String separator);

    /**
     * 将字典标签反向还原为字典值
     *
     * @param dictCategory 字典类别
     * @param dictLabel    字典标签，支持多值以 separator 分隔
     * @param separator    多值分隔符
     * @return 字典值；未找到字典或标签为空时返回空字符串
     */
    String toValue(String dictCategory, String dictLabel, String separator);

    /**
     * 获取指定类别的全部字典标签，用于生成导入模板下拉选项
     *
     * @param dictCategory 字典类别
     * @return 以逗号分隔的字典标签；未找到字典时返回空字符串
     */
    String getLabels(String dictCategory);
}
