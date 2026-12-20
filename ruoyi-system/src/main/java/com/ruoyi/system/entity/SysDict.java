package com.ruoyi.system.entity;

import com.github.haihuoshu.framework.mybatis.BaseEntity;
import com.github.haihuoshu.framework.mybatis.UpdateOnDuplicate;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 字典表（类别与数据合并）
 * <p>
 * 单表节点语义：dict_category = 'dict_category' 的行为字典类别节点，
 * 其余行为字典数据节点，其 dict_category 为所属类别的编码。
 *
 * @author haihuoshu
 */
@Table(value = "sys_dict")
@Data
public class SysDict extends BaseEntity {

    /**
     * 字典类别：类别节点固定为 dict_category，数据节点为所属类别编码
     */
    private String dictCategory;
    /**
     * 字典标签：类别节点为类别名称，数据节点为数据标签
     */
    @UpdateOnDuplicate
    private String dictLabel;
    /**
     * 字典键值：类别节点为类别编码，数据节点为数据键值
     */
    private String dictValue;
    /**
     * 字典排序
     */
    @UpdateOnDuplicate
    private Long dictSort;
    /**
     * 样式属性（其他样式扩展）
     */
    @UpdateOnDuplicate
    private String cssClass;
    /**
     * 表格回显样式
     */
    @UpdateOnDuplicate
    private String listClass;
    /**
     * 是否默认（Y是 N否）
     */
    @UpdateOnDuplicate
    private String isDefault;
    /**
     * 状态（0正常 1停用）
     */
    @UpdateOnDuplicate
    private String status;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

}