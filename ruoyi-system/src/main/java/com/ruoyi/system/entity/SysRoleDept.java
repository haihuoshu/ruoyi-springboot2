package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.io.Serializable;

/**
 * 角色和部门关联 sys_role_dept
 * <p>
 * 纯关联表，(role_id, dept_id) 为复合主键，无独立主键与审计语义，故不继承 BaseEntity、不使用雪花ID。
 *
 * @author haihuoshu
 */
@Table(value = "sys_role_dept")
@Data
public class SysRoleDept implements Serializable {

    /**
     * 角色ID
     */
    @Id(keyType = KeyType.None)
    private Long roleId;

    /**
     * 部门ID
     */
    @Id(keyType = KeyType.None)
    private Long deptId;

}