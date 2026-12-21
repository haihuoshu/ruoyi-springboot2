package com.ruoyi.system.service.impl;

import com.github.haihuoshu.framework.redis.CacheConstants;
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
import org.springframework.cache.annotation.CachePut;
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
    @Cacheable(cacheNames = CacheConstants.SYS_CONFIG_CACHE_NAME, key = "#configKey")
    @Override
    public String getConfigValue(String configKey) {
        SysConfig config = sysConfigMapper.selectOneByConfigKey(configKey);
        if (Objects.nonNull(config)) {
            return config.getConfigValue();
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
            SysConfig config = sysConfigMapper.selectOneByConfigKey(CAPTCHA_CONFIG_KEY);
            if (Objects.nonNull(config)) {
                return config.getConfigValue();
            }
            return StringUtils.EMPTY;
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
     * @return 配置值，用于返回给前端
     */
    @CachePut(cacheNames = CacheConstants.SYS_CONFIG_CACHE_NAME, key = "#dto.configKey")
    @Override
    public String createConfig(SysConfigCreateDto dto) {
        this.validateConfigKeyUnique(null, dto.getConfigKey());

        SysConfig entity = sysConfigConverter.toEntity(dto);

        sysConfigMapper.insert(entity);

        return entity.getConfigValue();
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
     * @return 配置值，用于返回给前端
     */
    @CachePut(cacheNames = CacheConstants.SYS_CONFIG_CACHE_NAME, key = "#dto.configKey")
    @Override
    public String updateConfig(SysConfigUpdateDto dto) {
        SysConfig config = this.validateConfigExists(dto.getId());

        this.validateConfigKeyUnique(dto.getId(), dto.getConfigKey());

        SysConfig entity = sysConfigConverter.toEntity(dto);

        sysConfigMapper.update(entity);

        if (ObjectUtils.notEqual(config.getConfigKey(), dto.getConfigKey())) {
            CacheUtils.evict(CacheConstants.SYS_CONFIG_CACHE_NAME, config.getConfigKey());
        }

        return entity.getConfigValue();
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
            CacheUtils.evict(CacheConstants.SYS_CONFIG_CACHE_NAME, configKey);
        }
    }

    /**
     * 重置参数缓存数据（发布清空与全量重建事件，提交后按顺序执行，保持原语义）
     */
    @Override
    public void refreshConfigCache() {
        CacheUtils.clear(CacheConstants.SYS_CONFIG_CACHE_NAME);

        List<SysConfig> configList = sysConfigMapper.selectAll();
        if (CollectionUtils.isNotEmpty(configList)) {

            for (SysConfig config : configList) {
                CacheUtils.put(CacheConstants.SYS_CONFIG_CACHE_NAME, config.getConfigKey(), config.getConfigValue());
            }
        }
    }

}
