package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.io.Serializable;

/**
 * 角色和菜单关联 sys_role_menu
 * <p>
 * 纯关联表，(role_id, menu_id) 为复合主键，无独立主键与审计语义，故不继承 BaseEntity、不使用雪花ID。
 *
 * @author haihuoshu
 */
@Table(value = "sys_role_menu")
@Data
public class SysRoleMenu implements Serializable {

    /**
     * 角色ID
     */
    @Id(keyType = KeyType.None)
    private Long roleId;

    /**
     * 菜单ID
     */
    @Id(keyType = KeyType.None)
    private Long menuId;

}