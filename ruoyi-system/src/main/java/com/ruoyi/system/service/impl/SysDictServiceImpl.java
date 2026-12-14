package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DictUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.converter.SysDictConverter;
import com.ruoyi.system.dto.SysDictCreateDto;
import com.ruoyi.system.dto.SysDictUpdateDto;
import com.ruoyi.system.entity.SysDict;
import com.ruoyi.system.mapper.SysDictMapper;
import com.ruoyi.system.query.SysDictQuery;
import com.ruoyi.system.service.SysDictService;
import com.ruoyi.system.vo.SysDictVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 字典表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysDictServiceImpl implements SysDictService {

    /**
     * 字典类别格式（小写字母开头，可含数字与下划线）
     */
    private static final String DICT_CATEGORY_PATTERN = "^[a-z][a-z0-9_]*$";

    @Resource
    private SysDictConverter sysDictConverter;
    @Resource
    private SysDictMapper sysDictMapper;

    /**
     * 应用就绪时初始化字典到缓存
     * <p>
     * 不使用 @PostConstruct：缓存变更监听器（@TransactionalEventListener）在全部单例
     * 实例化完成后才注册，@PostConstruct 阶段发布的事件无监听器接收会丢失。
     * 应用就绪后无事务上下文，事件监听器按 fallback 立即执行，保持「清空 + 全量重建」的预热语义。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        DictUtils.clearDictCache();
        loadingDictCache();
    }

    /**
     * 分页查询字典数据列表（仅数据节点）
     *
     * @param query 字典查询参数
     * @return 字典数据分页对象
     */
    @Override
    public Page<SysDictVo> pageDict(SysDictQuery query) {
        return sysDictMapper.selectPageByQuery(query)
                .map(sysDictConverter::toVo);
    }

    /**
     * 分页查询字典类别列表（仅类别节点）
     *
     * @param query 字典查询参数
     * @return 字典类别分页对象
     */
    @Override
    public Page<SysDictVo> pageDictCategory(SysDictQuery query) {
        return sysDictMapper.selectCategoryPageByQuery(query)
                .map(sysDictConverter::toVo);
    }

    /**
     * 查询字典类别列表（不分页，用于导出）
     *
     * @param query 字典查询参数
     * @return 字典类别列表
     */
    @Override
    public List<SysDictVo> listDict(SysDictQuery query) {
        return sysDictMapper.selectListByQuery(query).stream()
                .map(sysDictConverter::toVo)
                .collect(Collectors.toList());
    }

    /**
     * 查询字典信息
     *
     * @param dictId 字典ID
     * @return 字典信息
     */
    @Override
    public SysDictVo getDict(Long dictId) {
        SysDict dict = this.validateDictExists(dictId);
        return sysDictConverter.toVo(dict);
    }

    /**
     * 根据字典类别查询字典数据（Spring Cache 缓存，未命中回源查询）
     *
     * @param dictCategory 字典类别（类别编码，即类别节点的 dict_value）
     * @return 字典数据列表
     */
    @Override
    @Cacheable(cacheNames = CacheConstants.SYS_DICT_CACHE_NAME, key = "#dictCategory")
    public List<SysDictData> getDictDataByCategory(String dictCategory) {
        return sysDictConverter.toDictDataList(sysDictMapper.selectDataListByCategory(dictCategory));
    }

    /**
     * 查询所有字典类别（用于选择框）
     *
     * @return 字典类别列表
     */
    @Override
    public List<SysDictVo> listDictCategoryAll() {
        return sysDictMapper.selectCategoryList().stream()
                .map(sysDictConverter::toVo)
                .collect(Collectors.toList());
    }

    /**
     * 新增字典
     *
     * @param dto 字典信息
     */
    @Override
    public void createDict(SysDictCreateDto dto) {
        if (this.isCategoryCreate(dto)) {
            this.createDictCategory(dto);
        } else {
            this.createDictData(dto);
        }
    }

    /**
     * 新增字典类别节点
     * <p>
     * 类别节点统一落库为：dict_category='dict_category'、
     * dict_label=类别名称、dict_value=类别编码。
     *
     * @param dto 字典信息
     */
    private void createDictCategory(SysDictCreateDto dto) {
        String categoryName = StringUtils.trimToNull(dto.getDictLabel());
        String categoryCode = StringUtils.trimToNull(dto.getDictValue());
        this.validateDictCategory(categoryName, categoryCode);
        this.validateDictCategoryUnique(null, categoryCode);

        SysDict entity = new SysDict();
        entity.setDictCategory(SysDictMapper.CATEGORY_NODE_VALUE);
        entity.setDictLabel(categoryName);
        entity.setDictValue(categoryCode);
        entity.setDictSort(ObjectUtils.defaultIfNull(dto.getDictSort(), 0L));
        entity.setStatus(StringUtils.defaultIfBlank(dto.getStatus(), UserConstants.DICT_NORMAL));
        entity.setRemark(dto.getRemark());

        // 唯一键（dict_category, dict_value）命中逻辑删除行时恢复该行，避免删除后无法重建同编码
        sysDictMapper.insertOnDuplicateKeyUpdate(entity);

        // 新类别没有数据节点，清除可能的残留缓存即可，等待按需回源
        DictUtils.removeDictCache(categoryCode);
        this.evictCategoryCache();
    }

    /**
     * 新增字典数据节点
     * <p>
     * 数据节点的 dict_category 固定取类别编码（类别节点 dict_value），
     * dict_label 为标签，dict_value 为键值。
     *
     * @param dto 字典信息
     */
    private void createDictData(SysDictCreateDto dto) {
        String categoryCode = StringUtils.trimToNull(dto.getDictCategory());
        if (StringUtils.isBlank(categoryCode)
                || SysDictMapper.CATEGORY_NODE_VALUE.equals(categoryCode)) {
            throw new ServiceException("字典类别编码不能为空");
        }
        if (Objects.isNull(sysDictMapper.selectCategoryByDictCategory(categoryCode))) {
            throw new ServiceException("字典类别不存在");
        }
        this.validateDictData(dto.getDictLabel(), dto.getDictValue());
        this.validateDictValueUnique(null, categoryCode, dto.getDictValue());

        SysDict entity = new SysDict();
        entity.setDictCategory(categoryCode);
        entity.setDictLabel(dto.getDictLabel());
        entity.setDictValue(dto.getDictValue());
        entity.setDictSort(ObjectUtils.defaultIfNull(dto.getDictSort(), 0L));
        entity.setCssClass(dto.getCssClass());
        entity.setListClass(dto.getListClass());
        entity.setIsDefault(StringUtils.defaultIfBlank(dto.getIsDefault(), "N"));
        entity.setStatus(StringUtils.defaultIfBlank(dto.getStatus(), UserConstants.DICT_NORMAL));
        entity.setRemark(dto.getRemark());

        // 唯一键（dict_category, dict_value）命中逻辑删除行时恢复该行，避免删除后无法重建同键值
        sysDictMapper.insertOnDuplicateKeyUpdate(entity);

        this.reloadDictCache(categoryCode);
    }

    /**
     * 修改字典
     *
     * @param dto 字典信息
     */
    @Override
    public void updateDict(SysDictUpdateDto dto) {
        SysDict dict = this.validateDictExists(dto.getId());

        if (this.isCategoryNode(dict)) {
            this.updateDictCategory(dict, dto);
        } else {
            this.updateDictData(dict, dto);
        }
    }

    /**
     * 修改字典类别节点（类别编码变更时级联更新数据节点并迁移缓存）
     *
     * @param dict 原字典类别节点
     * @param dto  字典信息
     */
    private void updateDictCategory(SysDict dict, SysDictUpdateDto dto) {
        String categoryName = StringUtils.trimToNull(dto.getDictLabel());
        String categoryCode = StringUtils.trimToNull(dto.getDictValue());
        this.validateDictCategory(categoryName, categoryCode);
        this.validateDictCategoryUnique(dict.getId(), categoryCode);

        String oldCategoryCode = StringUtils.trimToNull(dict.getDictValue());
        boolean categoryCodeChanged = !Objects.equals(oldCategoryCode, categoryCode);
        if (categoryCodeChanged && StringUtils.isNotBlank(oldCategoryCode)) {
            List<SysDict> children = sysDictMapper.selectDataListByCategoryForUpdate(oldCategoryCode);
            for (SysDict child : children) {
                SysDict update = new SysDict();
                update.setId(child.getId());
                update.setDictCategory(categoryCode);
                sysDictMapper.update(update);
            }
        }

        SysDict entity = new SysDict();
        entity.setId(dict.getId());
        entity.setDictCategory(SysDictMapper.CATEGORY_NODE_VALUE);
        entity.setDictLabel(categoryName);
        entity.setDictValue(categoryCode);
        entity.setDictSort(dto.getDictSort());
        entity.setStatus(dto.getStatus());
        entity.setRemark(dto.getRemark());

        int row = sysDictMapper.update(entity);

        if (categoryCodeChanged) {
            if (StringUtils.isNotBlank(oldCategoryCode)) {
                DictUtils.removeDictCache(oldCategoryCode);
            }
            DictUtils.removeDictCache(categoryCode);
            if (row > 0) {
                this.reloadDictCache(categoryCode);
            }
        }
        this.evictCategoryCache();
    }

    /**
     * 修改字典数据节点（所属类别不可变更）
     *
     * @param dict 原字典数据节点
     * @param dto  字典信息
     */
    private void updateDictData(SysDict dict, SysDictUpdateDto dto) {
        String categoryCode = StringUtils.trimToNull(dict.getDictCategory());
        if (StringUtils.isBlank(categoryCode)
                || SysDictMapper.CATEGORY_NODE_VALUE.equals(categoryCode)) {
            throw new ServiceException("字典数据所属类别编码为空，请先修复字典数据");
        }
        if (Objects.isNull(sysDictMapper.selectCategoryByDictCategory(categoryCode))) {
            throw new ServiceException("字典类别不存在");
        }
        this.validateDictData(dto.getDictLabel(), dto.getDictValue());
        this.validateDictValueUnique(dict.getId(), categoryCode, dto.getDictValue());

        SysDict entity = new SysDict();
        entity.setId(dict.getId());
        entity.setDictCategory(categoryCode);
        entity.setDictLabel(dto.getDictLabel());
        entity.setDictValue(dto.getDictValue());
        entity.setDictSort(dto.getDictSort());
        entity.setCssClass(dto.getCssClass());
        entity.setListClass(dto.getListClass());
        entity.setIsDefault(dto.getIsDefault());
        entity.setStatus(dto.getStatus());
        entity.setRemark(dto.getRemark());

        int row = sysDictMapper.update(entity);

        if (row > 0) {
            this.reloadDictCache(categoryCode);
        }
    }

    /**
     * 批量删除字典
     *
     * @param dictIds 需要删除的字典ID
     */
    @Override
    public void deleteDict(List<Long> dictIds) {
        List<SysDict> dictList = sysDictMapper.selectListByIds(dictIds);
        if (CollectionUtils.isEmpty(dictList)) {
            return;
        }

        boolean categoryRemoved = false;
        Set<String> removedDataCategories = new LinkedHashSet<>();
        Set<String> reloadDataCategories = new LinkedHashSet<>();

        for (SysDict dict : dictList) {
            if (this.isCategoryNode(dict)) {
                String categoryCode = StringUtils.trimToNull(dict.getDictValue());
                if (StringUtils.isBlank(categoryCode)) {
                    throw new ServiceException("字典类别编码为空，请先修复字典类别数据");
                }
                if (sysDictMapper.countDataByCategory(categoryCode) > 0) {
                    String categoryName = StringUtils.trimToNull(dict.getDictLabel());
                    if (StringUtils.isBlank(categoryName)) {
                        categoryName = categoryCode;
                    }
                    throw new ServiceException(String.format("字典【%1$s】已分配,不能删除", categoryName));
                }
                categoryRemoved = true;
                removedDataCategories.add(categoryCode);
            } else {
                String categoryCode = StringUtils.trimToNull(dict.getDictCategory());
                if (StringUtils.isNotBlank(categoryCode)
                        && !SysDictMapper.CATEGORY_NODE_VALUE.equals(categoryCode)) {
                    reloadDataCategories.add(categoryCode);
                }
            }
        }

        sysDictMapper.deleteBatchByIds(dictIds);

        if (categoryRemoved) {
            this.evictCategoryCache();
        }
        removedDataCategories.forEach(DictUtils::removeDictCache);
        reloadDataCategories.forEach(this::reloadDictCache);
    }

    /**
     * 刷新字典缓存
     */
    @Override
    public void refreshDictCache() {
        DictUtils.clearDictCache();
        loadingDictCache();
    }

    /**
     * 加载字典缓存数据（按类别分组、按排序升序）
     */
    private void loadingDictCache() {
        Map<String, List<SysDict>> dictDataMap = sysDictMapper.selectAllDataList().stream()
                .collect(Collectors.groupingBy(SysDict::getDictCategory));

        for (Map.Entry<String, List<SysDict>> entry : dictDataMap.entrySet()) {
            List<SysDictData> dictDatas = entry.getValue().stream()
                    .sorted(Comparator.comparing(SysDict::getDictSort, Comparator.nullsFirst(Comparator.naturalOrder())))
                    .map(sysDictConverter::toDictData)
                    .collect(Collectors.toList());
            DictUtils.setDictCache(entry.getKey(), dictDatas);
        }
    }

    /**
     * 重新加载指定类别的字典数据缓存
     *
     * @param categoryCode 类别编码（类别节点 dict_value）
     */
    private void reloadDictCache(String categoryCode) {
        List<SysDictData> dictDatas = sysDictConverter.toDictDataList(sysDictMapper.selectDataListByCategory(categoryCode));
        DictUtils.setDictCache(categoryCode, dictDatas);
    }

    /**
     * 驱逐类别节点缓存（保留键 dict_category）
     */
    private void evictCategoryCache() {
        DictUtils.removeDictCache(SysDictMapper.CATEGORY_NODE_VALUE);
    }

    /**
     * 判断新增请求是否创建字典类别节点
     * <p>
     * 类别节点不携带类别编码（或显式传 dict_category），数据节点必须携带所属类别编码。
     *
     * @param dto 字典信息
     * @return true为类别节点，false为数据节点
     */
    private boolean isCategoryCreate(SysDictCreateDto dto) {
        String dictCategory = StringUtils.trimToNull(dto.getDictCategory());
        return Objects.isNull(dictCategory) || SysDictMapper.CATEGORY_NODE_VALUE.equals(dictCategory);
    }

    /**
     * 判断是否字典类别节点
     *
     * @param dict 字典信息
     * @return true为类别节点，false为数据节点
     */
    private boolean isCategoryNode(SysDict dict) {
        return SysDictMapper.CATEGORY_NODE_VALUE.equals(StringUtils.trimToNull(dict.getDictCategory()));
    }

    /**
     * 校验字典是否存在
     *
     * @param dictId 字典ID
     * @return 字典信息
     */
    private SysDict validateDictExists(Long dictId) {
        SysDict dict = sysDictMapper.selectOneById(dictId);
        if (Objects.isNull(dict)) {
            throw new ServiceException("字典不存在");
        }
        return dict;
    }

    /**
     * 校验字典类别节点必填项与格式
     *
     * @param categoryName 类别名称
     * @param categoryCode 类别编码
     */
    private void validateDictCategory(String categoryName, String categoryCode) {
        if (StringUtils.isBlank(categoryName)) {
            throw new ServiceException("字典类别名称不能为空");
        }
        if (StringUtils.isBlank(categoryCode)) {
            throw new ServiceException("字典类别编码不能为空");
        }
        if (SysDictMapper.CATEGORY_NODE_VALUE.equals(categoryCode)) {
            throw new ServiceException("字典类别编码不能使用系统保留值 dict_category");
        }
        if (!categoryCode.matches(DICT_CATEGORY_PATTERN)) {
            throw new ServiceException("字典类别编码必须以字母开头，且只能为（小写字母，数字，下划线）");
        }
    }

    /**
     * 校验字典数据节点必填项
     *
     * @param dictLabel 字典标签
     * @param dictValue 字典键值
     */
    private void validateDictData(String dictLabel, String dictValue) {
        if (StringUtils.isBlank(dictLabel)) {
            throw new ServiceException("字典标签不能为空");
        }
        if (StringUtils.isBlank(dictValue)) {
            throw new ServiceException("字典键值不能为空");
        }
    }

    /**
     * 校验字典类别编码是否唯一
     *
     * @param dictId       字典ID
     * @param categoryCode 类别编码
     */
    private void validateDictCategoryUnique(Long dictId, String categoryCode) {
        SysDict dict = sysDictMapper.selectCategoryByDictCategory(categoryCode);
        if (Objects.nonNull(dict) && ObjectUtils.notEqual(dict.getId(), dictId)) {
            throw new ServiceException("字典类别编码已存在");
        }
    }

    /**
     * 校验字典键值在同类别内是否唯一
     *
     * @param dictId       字典ID
     * @param categoryCode 类别编码
     * @param dictValue    字典键值
     */
    private void validateDictValueUnique(Long dictId, String categoryCode, String dictValue) {
        SysDict dict = sysDictMapper.selectDataByCategoryAndValue(categoryCode, dictValue);
        if (Objects.nonNull(dict) && ObjectUtils.notEqual(dict.getId(), dictId)) {
            throw new ServiceException("字典键值在该字典类别内已存在");
        }
    }

}
