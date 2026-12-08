package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户和角色关联 sys_user_role
 * <p>
 * 纯关联表，(user_id, role_id) 为复合主键，无独立主键与审计语义，故不继承 BaseEntity、不使用雪花ID。
 *
 * @author haihuoshu
 */
@Table(value = "sys_user_role")
@Data
public class SysUserRole implements Serializable {

    /**
     * 用户ID
     */
    @Id(keyType = KeyType.None)
    private Long userId;

    /**
     * 角色ID
     */
    @Id(keyType = KeyType.None)
    private Long roleId;

}