package com.ruoyi.system.entity;

import com.github.haihuoshu.framework.mybatis.BaseEntity;
import com.github.haihuoshu.framework.mybatis.UpdateOnDuplicate;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 角色表
 *
 * @author haihuoshu
 */
@Table(value = "sys_role")
@Data
public class SysRole extends BaseEntity {

    /**
     * 角色名称
     */
    @UpdateOnDuplicate
    private String roleName;
    /**
     * 角色权限字符串
     */
    @UpdateOnDuplicate
    private String roleKey;
    /**
     * 显示顺序
     */
    @UpdateOnDuplicate
    private Integer roleSort;
    /**
     * 数据范围（1全部数据权限 2自定数据权限 3本部门数据权限 4本部门及以下数据权限 5仅本人数据权限）
     */
    @UpdateOnDuplicate
    private String dataScope;
    /**
     * 菜单树选择项是否关联显示
     */
    @UpdateOnDuplicate
    private Boolean menuCheckStrictly;
    /**
     * 部门树选择项是否关联显示
     */
    @UpdateOnDuplicate
    private Boolean deptCheckStrictly;
    /**
     * 角色状态（0正常 1停用）
     */
    @UpdateOnDuplicate
    private String status;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

}