package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.entity.SysLogininfor;
import com.ruoyi.system.query.SysLogininforQuery;
import com.ruoyi.system.vo.SysLogininforVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 系统访问记录表 服务层
 *
 * @author haihuoshu
 */
public interface SysLogininforService {

    /**
     * 新增登录日志
     *
     * @param logininfor 登录日志对象
     */
    void insertLogininfor(SysLogininfor logininfor);

    /**
     * 分页查询登录日志列表
     *
     * @param query 登录日志查询参数
     * @return 登录日志分页对象
     */
    Page<SysLogininforVo> pageLogininfor(@Valid SysLogininforQuery query);

    /**
     * 查询登录日志列表（不分页，用于导出）
     *
     * @param query 登录日志查询参数
     * @return 登录日志列表
     */
    List<SysLogininforVo> listLogininfor(SysLogininforQuery query);

    /**
     * 批量删除登录日志
     *
     * @param infoIds 需要删除的登录日志ID
     */
    void deleteLogininfor(List<Long> infoIds);

    /**
     * 清空登录日志
     */
    void cleanLogininfor();

}