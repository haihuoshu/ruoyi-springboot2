package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.dto.SysConfigCreateDto;
import com.ruoyi.system.dto.SysConfigUpdateDto;
import com.ruoyi.system.query.SysConfigQuery;
import com.ruoyi.system.vo.SysConfigVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 配置表 服务层
 *
 * @author haihuoshu
 */
public interface SysConfigService {

    /**
     * 分页查询配置列表
     *
     * @param query 配置查询参数
     * @return 配置分页对象
     */
    Page<SysConfigVo> pageConfig(@Valid SysConfigQuery query);

    /**
     * 查询配置列表（不分页，用于导出）
     *
     * @param query 配置查询参数
     * @return 配置列表
     */
    List<SysConfigVo> listConfig(SysConfigQuery query);

    /**
     * 查询配置信息
     *
     * @param configId 配置ID
     * @return 配置信息
     */
    SysConfigVo getConfig(Long configId);

    /**
     * 查询配置值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    String getConfigValue(String configKey);

    /**
     * 获取验证码开关
     *
     * @return true开启，false关闭
     */
    boolean getCaptchaEnabled();

    /**
     * 新增配置
     *
     * @param dto 配置信息
     * @return 配置值，用于返回给前端
     */
    String createConfig(@Valid SysConfigCreateDto dto);

    /**
     * 修改配置
     *
     * @param dto 配置信息
     * @return 配置值，用于返回给前端
     */
    String updateConfig(@Valid SysConfigUpdateDto dto);

    /**
     * 删除配置
     *
     * @param configIds 需要删除的配置ID
     */
    void deleteConfig(List<Long> configIds);

    /**
     * 刷新配置缓存
     */
    void refreshConfigCache();

}
