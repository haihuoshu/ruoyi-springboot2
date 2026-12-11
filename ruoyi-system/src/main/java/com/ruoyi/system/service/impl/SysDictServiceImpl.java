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
     * @param dictCategory 字典类别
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
        if (this.isCategoryNode(dto.getParentId())) {
            this.createDictCategory(dto);
        } else {
            this.createDictData(dto);
        }
    }

    /**
     * 新增字典类别节点
     *
     * @param dto 字典信息
     */
    private void createDictCategory(SysDictCreateDto dto) {
        this.validateDictCategory(dto.getDictName(), dto.getDictCategory());
        this.validateDictCategoryUnique(null, dto.getDictCategory());

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setDictValue(StringUtils.EMPTY);
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.DICT_NORMAL));

        sysDictMapper.insertOnDuplicateKeyUpdate(entity);

        DictUtils.setDictCache(entity.getDictCategory(), new ArrayList<>());
    }

    /**
     * 新增字典数据节点
     *
     * @param dto 字典信息
     */
    private void createDictData(SysDictCreateDto dto) {
        SysDict parent = this.validateDictExists(dto.getParentId());
        if (!this.isCategoryNode(parent.getParentId())) {
            throw new ServiceException("字典数据只能挂载在字典类别下");
        }
        this.validateDictData(dto.getDictLabel(), dto.getDictValue());
        this.validateDictValueUnique(null, parent.getDictCategory(), dto.getDictValue());

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setParentId(parent.getId());
        entity.setDictCategory(parent.getDictCategory());
        entity.setDictName(null);
        entity.setDictSort(ObjectUtils.defaultIfNull(entity.getDictSort(), 0L));
        entity.setIsDefault(StringUtils.defaultIfBlank(entity.getIsDefault(), "N"));
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.DICT_NORMAL));

        sysDictMapper.insertOnDuplicateKeyUpdate(entity);

        this.reloadDictCache(parent.getDictCategory());
    }

    /**
     * 修改字典
     *
     * @param dto 字典信息
     */
    @Override
    public void updateDict(SysDictUpdateDto dto) {
        SysDict dict = this.validateDictExists(dto.getId());

        if (this.isCategoryNode(dict.getParentId())) {
            this.updateDictCategory(dict, dto);
        } else {
            this.updateDictData(dict, dto);
        }
    }

    /**
     * 修改字典类别节点（类别变更时同步子节点并迁移缓存）
     *
     * @param dict 原字典类别节点
     * @param dto  字典信息
     */
    private void updateDictCategory(SysDict dict, SysDictUpdateDto dto) {
        this.validateDictCategory(dto.getDictName(), dto.getDictCategory());
        this.validateDictCategoryUnique(dict.getId(), dto.getDictCategory());

        if (ObjectUtils.notEqual(dict.getDictCategory(), dto.getDictCategory())) {
            List<SysDict> children = sysDictMapper.selectChildByParentId(dict.getId());
            for (SysDict child : children) {
                SysDict update = new SysDict();
                update.setId(child.getId());
                update.setDictCategory(dto.getDictCategory());
                sysDictMapper.update(update);
            }
            DictUtils.removeDictCache(dict.getDictCategory());
        }

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setDictValue(StringUtils.EMPTY);

        int row = sysDictMapper.update(entity);
        if (row > 0) {
            this.reloadDictCache(entity.getDictCategory());
        }
    }

    /**
     * 修改字典数据节点（所属类别不可变更）
     *
     * @param dict 原字典数据节点
     * @param dto  字典信息
     */
    private void updateDictData(SysDict dict, SysDictUpdateDto dto) {
        this.validateDictData(dto.getDictLabel(), dto.getDictValue());
        this.validateDictValueUnique(dict.getId(), dict.getDictCategory(), dto.getDictValue());

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setParentId(dict.getParentId());
        entity.setDictCategory(dict.getDictCategory());
        entity.setDictName(null);

        int row = sysDictMapper.update(entity);
        if (row > 0) {
            this.reloadDictCache(dict.getDictCategory());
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

        List<String> removedCategories = new ArrayList<>();
        Set<String> reloadCategories = new LinkedHashSet<>();

        for (SysDict dict : dictList) {
            if (this.isCategoryNode(dict.getParentId())) {
                if (sysDictMapper.countChildByParentId(dict.getId()) > 0) {
                    throw new ServiceException(String.format("字典【%1$s】已分配,不能删除", dict.getDictName()));
                }
                removedCategories.add(dict.getDictCategory());
            } else {
                reloadCategories.add(dict.getDictCategory());
            }
        }

        sysDictMapper.deleteBatchByIds(dictIds);

        removedCategories.forEach(DictUtils::removeDictCache);
        reloadCategories.forEach(this::reloadDictCache);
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
     * 重新加载指定类别的字典缓存
     *
     * @param dictCategory 字典类别
     */
    private void reloadDictCache(String dictCategory) {
        List<SysDictData> dictDatas = sysDictConverter.toDictDataList(sysDictMapper.selectDataListByCategory(dictCategory));
        DictUtils.setDictCache(dictCategory, dictDatas);
    }

    /**
     * 判断是否字典类别节点
     *
     * @param parentId 父字典ID
     * @return true为类别节点，false为数据节点
     */
    private boolean isCategoryNode(Long parentId) {
        return Objects.equals(parentId, SysDictMapper.CATEGORY_PARENT_ID);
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
     * @param dictName     字典名称
     * @param dictCategory 字典类别
     */
    private void validateDictCategory(String dictName, String dictCategory) {
        if (StringUtils.isBlank(dictName)) {
            throw new ServiceException("字典名称不能为空");
        }
        if (StringUtils.isBlank(dictCategory)) {
            throw new ServiceException("字典类别不能为空");
        }
        if (!dictCategory.matches(DICT_CATEGORY_PATTERN)) {
            throw new ServiceException("字典类别必须以字母开头，且只能为（小写字母，数字，下划线）");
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
     * 校验字典类别是否唯一
     *
     * @param dictId       字典ID
     * @param dictCategory 字典类别
     */
    private void validateDictCategoryUnique(Long dictId, String dictCategory) {
        SysDict dict = sysDictMapper.selectCategoryByDictCategory(dictCategory);
        if (Objects.nonNull(dict) && ObjectUtils.notEqual(dict.getId(), dictId)) {
            throw new ServiceException("字典类别已存在");
        }
    }

    /**
     * 校验字典键值在同类别内是否唯一
     *
     * @param dictId       字典ID
     * @param dictCategory 字典类别
     * @param dictValue    字典键值
     */
    private void validateDictValueUnique(Long dictId, String dictCategory, String dictValue) {
        SysDict dict = sysDictMapper.selectDataByCategoryAndValue(dictCategory, dictValue);
        if (Objects.nonNull(dict) && ObjectUtils.notEqual(dict.getId(), dictId)) {
            throw new ServiceException("字典键值在该字典类别内已存在");
        }
    }

}
