package com.ruoyi.system.entity;

import com.github.haihuoshu.framework.mybatis.BaseEntity;
import com.github.haihuoshu.framework.mybatis.UpdateOnDuplicate;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表
 *
 * @author haihuoshu
 */
@Table(value = "sys_user")
@Data
public class SysUser extends BaseEntity {

    /**
     * 部门ID
     */
    @UpdateOnDuplicate
    private Long deptId;
    /**
     * 用户账号
     */
    @UpdateOnDuplicate
    private String userName;
    /**
     * 用户昵称
     */
    @UpdateOnDuplicate
    private String nickName;
    /**
     * 用户邮箱
     */
    @UpdateOnDuplicate
    private String email;
    /**
     * 手机号码
     */
    @UpdateOnDuplicate
    private String phonenumber;
    /**
     * 用户性别（0男 1女 2未知）
     */
    @UpdateOnDuplicate
    private String sex;
    /**
     * 头像地址
     */
    @UpdateOnDuplicate
    private String avatar;
    /**
     * 密码
     */
    @UpdateOnDuplicate
    private String password;
    /**
     * 账号状态（0正常 1停用）
     */
    @UpdateOnDuplicate
    private String status;
    /**
     * 最后登录IP
     */
    @UpdateOnDuplicate
    private String loginIp;
    /**
     * 最后登录时间
     */
    @UpdateOnDuplicate
    private LocalDateTime loginDate;
    /**
     * 密码最后更新时间
     */
    @UpdateOnDuplicate
    private LocalDateTime pwdUpdateDate;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

}