package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.converter.SysLogininforConverter;
import com.ruoyi.system.entity.SysLogininfor;
import com.ruoyi.system.mapper.SysLogininforMapper;
import com.ruoyi.system.query.SysLogininforQuery;
import com.ruoyi.system.service.SysLogininforService;
import com.ruoyi.system.vo.SysLogininforVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 系统访问记录表 服务层实现
 *
 * @author haihuoshu
 */
@Service
public class SysLogininforServiceImpl implements SysLogininforService {

    @Resource
    private SysLogininforConverter sysLogininforConverter;
    @Resource
    private SysLogininforMapper sysLogininforMapper;

    /**
     * 新增登录日志
     *
     * @param logininfor 登录日志对象
     */
    @Override
    public void insertLogininfor(SysLogininfor logininfor) {
        if (Objects.isNull(logininfor.getLoginTime())) {
            logininfor.setLoginTime(LocalDateTime.now());
        }

        sysLogininforMapper.insert(logininfor);
    }

    /**
     * 分页查询登录日志列表
     *
     * @param query 登录日志查询参数
     * @return 登录日志分页对象
     */
    @Override
    public Page<SysLogininforVo> pageLogininfor(SysLogininforQuery query) {
        return sysLogininforMapper.selectPageByQuery(query)
                .map(sysLogininforConverter::toVo);
    }

    /**
     * 查询登录日志列表（不分页，用于导出）
     *
     * @param query 登录日志查询参数
     * @return 登录日志列表
     */
    @Override
    public List<SysLogininforVo> listLogininfor(SysLogininforQuery query) {
        return sysLogininforConverter.toVo(sysLogininforMapper.selectListByQuery(query));
    }

    /**
     * 批量删除登录日志
     *
     * @param infoIds 需要删除的登录日志ID
     */
    @Override
    public void deleteLogininfor(List<Long> infoIds) {
        sysLogininforMapper.deleteBatchByIds(infoIds);
    }

    /**
     * 清空登录日志
     */
    @Override
    public void cleanLogininfor() {
        sysLogininforMapper.cleanLogininfor();
    }

}