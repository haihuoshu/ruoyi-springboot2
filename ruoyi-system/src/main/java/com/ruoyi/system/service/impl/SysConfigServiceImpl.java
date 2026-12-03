package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.converter.SysConfigConverter;
import com.ruoyi.system.dto.SysConfigCreateDto;
import com.ruoyi.system.dto.SysConfigUpdateDto;
import com.ruoyi.system.entity.SysConfig;
import com.ruoyi.system.mapper.SysConfigMapper;
import com.ruoyi.system.query.SysConfigQuery;
import com.ruoyi.system.service.SysConfigService;
import com.ruoyi.system.vo.SysConfigVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 配置表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Resource
    private SysConfigConverter sysConfigConverter;
    @Resource
    private SysConfigMapper sysConfigMapper;

    @Resource
    private RedisCache redisCache;

    /**
     * 分页查询配置列表
     *
     * @param query 配置查询参数
     * @return 配置分页对象
     */
    @Override
    public Page<SysConfigVo> pageConfig(SysConfigQuery query) {
        return sysConfigMapper.selectPageByQuery(query)
                .map(sysConfigConverter::toVo);
    }

    /**
     * 查询配置列表（不分页，用于导出）
     *
     * @param query 配置查询参数
     * @return 配置列表
     */
    @Override
    public List<SysConfigVo> listConfig(SysConfigQuery query) {
        return sysConfigConverter.toVo(sysConfigMapper.selectListByQuery(query));
    }

    /**
     * 查询配置信息
     *
     * @param configId 配置ID
     * @return 配置信息
     */
    @Override
    public SysConfigVo getConfig(Long configId) {
        SysConfig config = this.validateConfigExists(configId);
        return sysConfigConverter.toVo(config);
    }

    /**
     * 查询配置值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    @Override
    public String getConfigValue(String configKey) {
        String configValue = redisCache.getCacheObject(getCacheKey(configKey));
        if (Objects.nonNull(configValue)) {
            return configValue;
        }

        SysConfig retConfig = sysConfigMapper.selectOneByConfigKey(configKey);
        if (Objects.nonNull(retConfig)) {
            redisCache.setCacheObject(getCacheKey(configKey), retConfig.getConfigValue());
            return retConfig.getConfigValue();
        }
        return StringUtils.EMPTY;
    }

    /**
     * 获取验证码开关
     *
     * @return true开启，false关闭
     */
    @Override
    public boolean getCaptchaEnabled() {
        String captchaEnabled = getConfigValue("sys.account.captchaEnabled");
        if (StringUtils.isEmpty(captchaEnabled)) {
            return false;
        }
        return Convert.toBool(captchaEnabled);
    }

    /**
     * 新增参数配置
     *
     * @param dto 参数配置信息
     */
    @Override
    public void createConfig(SysConfigCreateDto dto) {
        this.validateConfigKeyUnique(null, dto.getConfigKey());

        SysConfig entity = sysConfigConverter.toEntity(dto);

        sysConfigMapper.insertOnDuplicateKeyUpdate(entity);

        redisCache.setCacheObject(getCacheKey(entity.getConfigKey()), entity.getConfigValue());
    }

    /**
     * 校验配置是否存在
     *
     * @param configId 配置ID
     * @return 配置信息
     */
    private SysConfig validateConfigExists(Long configId) {
        SysConfig config = sysConfigMapper.selectOneById(configId);
        if (Objects.isNull(config)) {
            throw new ServiceException("配置不存在");
        }
        return config;
    }

    /**
     * 校验配置键是否唯一
     *
     * @param configId  配置ID
     * @param configKey 配置键名
     */
    public void validateConfigKeyUnique(Long configId, String configKey) {
        SysConfig config = sysConfigMapper.selectOneByConfigKey(configKey);
        if (Objects.nonNull(config) && ObjectUtils.notEqual(config.getId(), configId)) {
            throw new ServiceException("配置键已存在");
        }
    }

    /**
     * 修改参数配置
     *
     * @param dto 参数配置信息
     */
    @Override
    public void updateConfig(SysConfigUpdateDto dto) {
        SysConfig config = this.validateConfigExists(dto.getId());

        this.validateConfigKeyUnique(dto.getId(), dto.getConfigKey());

        if (ObjectUtils.notEqual(config.getConfigKey(), dto.getConfigKey())) {
            redisCache.deleteObject(getCacheKey(config.getConfigKey()));
        }

        SysConfig entity = sysConfigConverter.toEntity(dto);

        int row = sysConfigMapper.update(entity);
        if (row > 0) {
            redisCache.setCacheObject(getCacheKey(entity.getConfigKey()), entity.getConfigValue());
        }
    }

    /**
     * 批量删除参数信息
     *
     * @param configIds 需要删除的参数ID
     */
    @Override
    public void deleteConfig(List<Long> configIds) {
        List<SysConfig> configList = sysConfigMapper.selectListByIds(configIds);

        List<String> configKeys = Lists.newArrayList();

        if (CollectionUtils.isNotEmpty(configList)) {
            configList.forEach(config -> {
                if (Objects.equals(UserConstants.YES, config.getConfigType())) {
                    throw new ServiceException(String.format("内置参数【%1$s】不能删除 ", config.getConfigKey()));
                }
                configKeys.add(this.getCacheKey(config.getConfigKey()));
            });
        }

        sysConfigMapper.deleteBatchByIds(configIds);

        redisCache.deleteObject(configKeys);
    }

    /**
     * 重置参数缓存数据
     */
    @Override
    public void refreshConfigCache() {
        Collection<String> keys = redisCache.keys(CacheConstants.SYS_CONFIG_KEY + "*");
        redisCache.deleteObject(keys);

        List<SysConfig> configList = sysConfigMapper.selectAll();
        if (CollectionUtils.isEmpty(configList)) {
            return;
        }
        for (SysConfig config : configList) {
            redisCache.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
    }

    /**
     * 获取缓存键
     *
     * @param configKey 参数键
     * @return 缓存键
     */
    private String getCacheKey(String configKey) {
        return CacheConstants.SYS_CONFIG_KEY + configKey;
    }

}
