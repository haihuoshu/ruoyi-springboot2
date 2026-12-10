package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Table;
import com.ruoyi.framework.mybatis.BaseEntity;
import com.ruoyi.framework.mybatis.UpdateOnDuplicate;
import lombok.Data;

/**
 * 字典表（类别与数据合并）
 * <p>
 * 树形结构：parentId 为 0 的是字典类别节点，子节点为字典数据。
 *
 * @author haihuoshu
 */
@Table(value = "sys_dict")
@Data
public class SysDict extends BaseEntity {

    /**
     * 父字典ID（0为字典类别节点）
     */
    @UpdateOnDuplicate
    private Long parentId;
    /**
     * 字典名称（类别节点）
     */
    @UpdateOnDuplicate
    private String dictName;
    /**
     * 字典类别
     */
    private String dictCategory;
    /**
     * 字典标签（数据节点）
     */
    @UpdateOnDuplicate
    private String dictLabel;
    /**
     * 字典键值（数据节点，类别节点为空串）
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