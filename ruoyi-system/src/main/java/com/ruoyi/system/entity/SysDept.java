package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Table;
import com.ruoyi.framework.mybatis.BaseEntity;
import com.ruoyi.framework.mybatis.UpdateOnDuplicate;
import lombok.Data;

/**
 * 部门表
 *
 * @author haihuoshu
 */
@Table(value = "sys_dept")
@Data
public class SysDept extends BaseEntity {

    /**
     * 父部门ID
     */
    @UpdateOnDuplicate
    private Long parentId;
    /**
     * 祖级列表
     */
    @UpdateOnDuplicate
    private String ancestors;
    /**
     * 部门名称
     */
    @UpdateOnDuplicate
    private String deptName;
    /**
     * 显示顺序
     */
    @UpdateOnDuplicate
    private Integer orderNum;
    /**
     * 负责人
     */
    @UpdateOnDuplicate
    private String leader;
    /**
     * 联系电话
     */
    @UpdateOnDuplicate
    private String phone;
    /**
     * 邮箱
     */
    @UpdateOnDuplicate
    private String email;
    /**
     * 部门状态（0正常 1停用）
     */
    @UpdateOnDuplicate
    private String status;

}