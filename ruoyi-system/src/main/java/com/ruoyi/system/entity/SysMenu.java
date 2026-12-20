package com.ruoyi.system.entity;

import com.github.haihuoshu.framework.mybatis.BaseEntity;
import com.github.haihuoshu.framework.mybatis.UpdateOnDuplicate;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 菜单权限表
 *
 * @author haihuoshu
 */
@Table(value = "sys_menu")
@Data
public class SysMenu extends BaseEntity {

    /**
     * 菜单名称
     */
    @UpdateOnDuplicate
    private String menuName;
    /**
     * 父菜单ID
     */
    @UpdateOnDuplicate
    private Long parentId;
    /**
     * 显示顺序
     */
    @UpdateOnDuplicate
    private Integer orderNum;
    /**
     * 路由地址
     */
    @UpdateOnDuplicate
    private String path;
    /**
     * 组件路径
     */
    @UpdateOnDuplicate
    private String component;
    /**
     * 路由参数
     */
    @UpdateOnDuplicate
    private String query;
    /**
     * 路由名称，默认和路由地址相同的驼峰格式
     */
    @UpdateOnDuplicate
    private String routeName;
    /**
     * 是否为外链（0是 1否）
     */
    @UpdateOnDuplicate
    private String isFrame;
    /**
     * 是否缓存（0缓存 1不缓存）
     */
    @UpdateOnDuplicate
    private String isCache;
    /**
     * 菜单类型（M目录 C菜单 F按钮）
     */
    @UpdateOnDuplicate
    private String menuType;
    /**
     * 显示状态（0显示 1隐藏）
     */
    @UpdateOnDuplicate
    private String visible;
    /**
     * 菜单状态（0正常 1停用）
     */
    @UpdateOnDuplicate
    private String status;
    /**
     * 权限标识
     */
    @UpdateOnDuplicate
    private String perms;
    /**
     * 菜单图标
     */
    @UpdateOnDuplicate
    private String icon;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

}