package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.converter.SysOperLogConverter;
import com.ruoyi.system.entity.SysOperLog;
import com.ruoyi.system.mapper.SysOperLogMapper;
import com.ruoyi.system.query.SysOperLogQuery;
import com.ruoyi.system.service.SysOperLogService;
import com.ruoyi.system.vo.SysOperLogVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 操作日志表 服务层实现
 *
 * @author haihuoshu
 */
@Service
public class SysOperLogServiceImpl implements SysOperLogService {

    @Resource
    private SysOperLogConverter sysOperLogConverter;
    @Resource
    private SysOperLogMapper sysOperLogMapper;

    /**
     * 新增操作日志
     *
     * @param operLog 操作日志对象
     */
    @Override
    public void insertOperlog(SysOperLog operLog) {
        if (Objects.isNull(operLog.getOperTime())) {
            operLog.setOperTime(LocalDateTime.now());
        }

        sysOperLogMapper.insert(operLog);
    }

    /**
     * 分页查询操作日志列表
     *
     * @param query 操作日志查询参数
     * @return 操作日志分页对象
     */
    @Override
    public Page<SysOperLogVo> pageOperLog(SysOperLogQuery query) {
        return sysOperLogMapper.selectPageByQuery(query)
                .map(sysOperLogConverter::toVo);
    }

    /**
     * 查询操作日志列表（不分页，用于导出）
     *
     * @param query 操作日志查询参数
     * @return 操作日志列表
     */
    @Override
    public List<SysOperLogVo> listOperLog(SysOperLogQuery query) {
        return sysOperLogConverter.toVo(sysOperLogMapper.selectListByQuery(query));
    }

    /**
     * 批量删除操作日志
     *
     * @param operIds 需要删除的操作日志ID
     */
    @Override
    public void deleteOperLog(List<Long> operIds) {
        sysOperLogMapper.deleteBatchByIds(operIds);
    }

    /**
     * 清空操作日志
     */
    @Override
    public void cleanOperLog() {
        sysOperLogMapper.cleanOperLog();
    }

}
