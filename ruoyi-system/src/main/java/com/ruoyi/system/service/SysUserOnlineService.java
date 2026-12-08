package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.system.query.SysUserOnlineQuery;
import com.ruoyi.system.vo.SysUserOnlineVo;

import java.util.List;

/**
 * 在线用户 服务层（会话数据存于 Redis，无数据库表）
 *
 * @author haihuoshu
 */
public interface SysUserOnlineService {

    /**
     * 查询在线用户列表（全量返回，不做服务端分页）
     *
     * @param query 查询条件（登录IP、用户名称）
     * @return 在线用户列表
     */
    List<SysUserOnlineVo> listOnline(SysUserOnlineQuery query);

    /**
     * 强退用户（删除登录令牌缓存）
     *
     * @param tokenId 会话编号
     */
    void forceLogout(String tokenId);

    /**
     * 通过登录地址查询信息
     *
     * @param ipaddr 登录地址
     * @param user   用户信息
     * @return 在线用户信息
     */
    SysUserOnlineVo selectOnlineByIpaddr(String ipaddr, LoginUser user);

    /**
     * 通过用户名称查询信息
     *
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    SysUserOnlineVo selectOnlineByUserName(String userName, LoginUser user);

    /**
     * 通过登录地址/用户名称查询信息
     *
     * @param ipaddr   登录地址
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    SysUserOnlineVo selectOnlineByInfo(String ipaddr, String userName, LoginUser user);

    /**
     * 设置在线用户信息
     *
     * @param user 用户信息
     * @return 在线用户
     */
    SysUserOnlineVo loginUserToUserOnline(LoginUser user);

}
