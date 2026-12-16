package com.ruoyi.system.service.impl;

import com.github.haihuoshu.framework.redis.CacheConstants;
import com.github.haihuoshu.framework.redis.CacheEventUtils;
import com.github.haihuoshu.framework.redis.CacheUtils;
import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.converter.SysConfigConverter;
import com.ruoyi.system.dto.SysConfigCreateDto;
import com.ruoyi.system.dto.SysConfigUpdateDto;
import com.ruoyi.system.entity.SysConfig;
import com.ruoyi.system.mapper.SysConfigMapper;
import com.ruoyi.system.query.SysConfigQuery;
import com.ruoyi.system.service.SysConfigService;
import com.ruoyi.system.vo.SysConfigVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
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

    /**
     * 验证码开关配置键
     */
    private static final String CAPTCHA_CONFIG_KEY = "sys.account.captchaEnabled";

    @Resource
    private SysConfigConverter sysConfigConverter;
    @Resource
    private SysConfigMapper sysConfigMapper;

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
     * 查询配置值（Spring Cache 缓存，未命中回源查询；结果为空串不缓存，与旧语义一致）
     *
     * @param configKey 配置键
     * @return 配置值
     */
    @Override
    @Cacheable(cacheNames = CacheConstants.SYS_CONFIG_CACHE_NAME, key = "#configKey", unless = "#result == ''")
    public String getConfigValue(String configKey) {
        SysConfig retConfig = sysConfigMapper.selectOneByConfigKey(configKey);
        if (Objects.nonNull(retConfig)) {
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
        // 同类自调用不走 AOP 代理，@Cacheable 无法生效，此处经 CacheUtils 直取（valueLoader 回源）
        String captchaEnabled = CacheUtils.get(CacheConstants.SYS_CONFIG_CACHE_NAME, CAPTCHA_CONFIG_KEY, () -> {
            SysConfig retConfig = sysConfigMapper.selectOneByConfigKey(CAPTCHA_CONFIG_KEY);
            return Objects.nonNull(retConfig) ? retConfig.getConfigValue() : null;
        });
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

        sysConfigMapper.insert(entity);

        if (StringUtils.isNotEmpty(entity.getConfigValue())) {
            CacheEventUtils.put(CacheConstants.SYS_CONFIG_CACHE_NAME, entity.getConfigKey(), entity.getConfigValue());
        }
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
            CacheEventUtils.evict(CacheConstants.SYS_CONFIG_CACHE_NAME, config.getConfigKey());
        }

        SysConfig entity = sysConfigConverter.toEntity(dto);

        int row = sysConfigMapper.update(entity);
        if (row > 0) {
            if (StringUtils.isNotEmpty(entity.getConfigValue())) {
                CacheEventUtils.put(CacheConstants.SYS_CONFIG_CACHE_NAME, entity.getConfigKey(), entity.getConfigValue());
            } else {
                // 配置值被清空：Spring Cache 禁用空值缓存，驱逐旧值，读时回源
                CacheEventUtils.evict(CacheConstants.SYS_CONFIG_CACHE_NAME, entity.getConfigKey());
            }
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

        List<String> configKeys = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(configList)) {
            configList.forEach(config -> {
                if (Objects.equals(UserConstants.YES, config.getConfigType())) {
                    throw new ServiceException(String.format("内置参数【%1$s】不能删除 ", config.getConfigKey()));
                }
                configKeys.add(config.getConfigKey());
            });
        }

        sysConfigMapper.deleteBatchByIds(configIds);

        for (String configKey : configKeys) {
            CacheEventUtils.evict(CacheConstants.SYS_CONFIG_CACHE_NAME, configKey);
        }
    }

    /**
     * 重置参数缓存数据（发布清空与全量重建事件，提交后按顺序执行，保持原语义）
     */
    @Override
    public void refreshConfigCache() {
        CacheEventUtils.evictAll(CacheConstants.SYS_CONFIG_CACHE_NAME);

        List<SysConfig> configList = sysConfigMapper.selectAll();
        if (CollectionUtils.isEmpty(configList)) {
            return;
        }
        for (SysConfig config : configList) {
            if (StringUtils.isNotEmpty(config.getConfigValue())) {
                CacheEventUtils.put(CacheConstants.SYS_CONFIG_CACHE_NAME, config.getConfigKey(), config.getConfigValue());
            }
        }
    }

}
