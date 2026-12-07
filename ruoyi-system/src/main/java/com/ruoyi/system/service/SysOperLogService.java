package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.entity.SysOperLog;
import com.ruoyi.system.query.SysOperLogQuery;
import com.ruoyi.system.vo.SysOperLogVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 操作日志表 服务层
 *
 * @author haihuoshu
 */
public interface SysOperLogService {

    /**
     * 新增操作日志
     *
     * @param operLog 操作日志对象
     */
    void insertOperlog(SysOperLog operLog);

    /**
     * 分页查询操作日志列表
     *
     * @param query 操作日志查询参数
     * @return 操作日志分页对象
     */
    Page<SysOperLogVo> pageOperLog(@Valid SysOperLogQuery query);

    /**
     * 查询操作日志列表（不分页，用于导出）
     *
     * @param query 操作日志查询参数
     * @return 操作日志列表
     */
    List<SysOperLogVo> listOperLog(SysOperLogQuery query);

    /**
     * 批量删除操作日志
     *
     * @param operIds 需要删除的操作日志ID
     */
    void deleteOperLog(List<Long> operIds);

    /**
     * 清空操作日志
     */
    void cleanOperLog();

}
