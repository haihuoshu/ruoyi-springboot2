package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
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
     * 字典类型格式（小写字母开头，可含数字与下划线）
     */
    private static final String DICT_TYPE_PATTERN = "^[a-z][a-z0-9_]*$";

    @Resource
    private SysDictConverter sysDictConverter;
    @Resource
    private SysDictMapper sysDictMapper;

    /**
     * 项目启动时，初始化字典到缓存
     */
    @PostConstruct
    public void init() {
        DictUtils.clearDictCache();
        loadingDictCache();
    }

    /**
     * 分页查询字典列表
     *
     * @param query 字典查询参数
     * @return 字典分页对象
     */
    @Override
    public Page<SysDictVo> pageDict(SysDictQuery query) {
        return sysDictMapper.selectPageByQuery(query)
                .map(sysDictConverter::toVo);
    }

    /**
     * 查询字典列表（不分页，用于导出）
     *
     * @param query 字典查询参数
     * @return 字典列表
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
     * 根据字典类型查询字典数据（优先读缓存）
     *
     * @param dictType 字典类型
     * @return 字典数据列表
     */
    @Override
    public List<SysDictData> getDictDataByType(String dictType) {
        List<SysDictData> dictDatas = DictUtils.getDictCache(dictType);
        if (StringUtils.isNotEmpty(dictDatas)) {
            return dictDatas;
        }

        dictDatas = sysDictConverter.toDictDataList(sysDictMapper.selectDataListByType(dictType));
        if (StringUtils.isNotEmpty(dictDatas)) {
            DictUtils.setDictCache(dictType, dictDatas);
        }
        return dictDatas;
    }

    /**
     * 查询所有字典类型（用于选择框）
     *
     * @return 字典类型列表
     */
    @Override
    public List<SysDictVo> listDictTypeAll() {
        return sysDictMapper.selectTypeList().stream()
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
        if (this.isTypeNode(dto.getParentId())) {
            this.createDictType(dto);
        } else {
            this.createDictData(dto);
        }
    }

    /**
     * 新增字典类型节点
     *
     * @param dto 字典信息
     */
    private void createDictType(SysDictCreateDto dto) {
        this.validateDictType(dto.getDictName(), dto.getDictType());
        this.validateDictTypeUnique(null, dto.getDictType());

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setDictValue(StringUtils.EMPTY);
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.DICT_NORMAL));

        sysDictMapper.insertOnDuplicateKeyUpdate(entity);

        DictUtils.setDictCache(entity.getDictType(), new ArrayList<>());
    }

    /**
     * 新增字典数据节点
     *
     * @param dto 字典信息
     */
    private void createDictData(SysDictCreateDto dto) {
        SysDict parent = this.validateDictExists(dto.getParentId());
        if (!this.isTypeNode(parent.getParentId())) {
            throw new ServiceException("字典数据只能挂载在字典类型下");
        }
        this.validateDictData(dto.getDictLabel(), dto.getDictValue());
        this.validateDictValueUnique(null, parent.getDictType(), dto.getDictValue());

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setParentId(parent.getId());
        entity.setDictType(parent.getDictType());
        entity.setDictName(null);
        entity.setDictSort(ObjectUtils.defaultIfNull(entity.getDictSort(), 0L));
        entity.setIsDefault(StringUtils.defaultIfBlank(entity.getIsDefault(), "N"));
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.DICT_NORMAL));

        sysDictMapper.insertOnDuplicateKeyUpdate(entity);

        this.reloadDictCache(parent.getDictType());
    }

    /**
     * 修改字典
     *
     * @param dto 字典信息
     */
    @Override
    public void updateDict(SysDictUpdateDto dto) {
        SysDict dict = this.validateDictExists(dto.getId());

        if (this.isTypeNode(dict.getParentId())) {
            this.updateDictType(dict, dto);
        } else {
            this.updateDictData(dict, dto);
        }
    }

    /**
     * 修改字典类型节点（类型变更时同步子节点并迁移缓存）
     *
     * @param dict 原字典类型节点
     * @param dto  字典信息
     */
    private void updateDictType(SysDict dict, SysDictUpdateDto dto) {
        this.validateDictType(dto.getDictName(), dto.getDictType());
        this.validateDictTypeUnique(dict.getId(), dto.getDictType());

        if (ObjectUtils.notEqual(dict.getDictType(), dto.getDictType())) {
            List<SysDict> children = sysDictMapper.selectChildByParentId(dict.getId());
            for (SysDict child : children) {
                SysDict update = new SysDict();
                update.setId(child.getId());
                update.setDictType(dto.getDictType());
                sysDictMapper.update(update);
            }
            DictUtils.removeDictCache(dict.getDictType());
        }

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setDictValue(StringUtils.EMPTY);

        int row = sysDictMapper.update(entity);
        if (row > 0) {
            this.reloadDictCache(entity.getDictType());
        }
    }

    /**
     * 修改字典数据节点（所属类型不可变更）
     *
     * @param dict 原字典数据节点
     * @param dto  字典信息
     */
    private void updateDictData(SysDict dict, SysDictUpdateDto dto) {
        this.validateDictData(dto.getDictLabel(), dto.getDictValue());
        this.validateDictValueUnique(dict.getId(), dict.getDictType(), dto.getDictValue());

        SysDict entity = sysDictConverter.toEntity(dto);
        entity.setParentId(dict.getParentId());
        entity.setDictType(dict.getDictType());
        entity.setDictName(null);

        int row = sysDictMapper.update(entity);
        if (row > 0) {
            this.reloadDictCache(dict.getDictType());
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

        List<String> removedTypes = new ArrayList<>();
        Set<String> reloadTypes = new LinkedHashSet<>();

        for (SysDict dict : dictList) {
            if (this.isTypeNode(dict.getParentId())) {
                if (sysDictMapper.countChildByParentId(dict.getId()) > 0) {
                    throw new ServiceException(String.format("字典【%1$s】已分配,不能删除", dict.getDictName()));
                }
                removedTypes.add(dict.getDictType());
            } else {
                reloadTypes.add(dict.getDictType());
            }
        }

        sysDictMapper.deleteBatchByIds(dictIds);

        removedTypes.forEach(DictUtils::removeDictCache);
        reloadTypes.forEach(this::reloadDictCache);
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
     * 加载字典缓存数据（按类型分组、按排序升序）
     */
    private void loadingDictCache() {
        Map<String, List<SysDict>> dictDataMap = sysDictMapper.selectAllDataList().stream()
                .collect(Collectors.groupingBy(SysDict::getDictType));

        for (Map.Entry<String, List<SysDict>> entry : dictDataMap.entrySet()) {
            List<SysDictData> dictDatas = entry.getValue().stream()
                    .sorted(Comparator.comparing(SysDict::getDictSort, Comparator.nullsFirst(Comparator.naturalOrder())))
                    .map(sysDictConverter::toDictData)
                    .collect(Collectors.toList());
            DictUtils.setDictCache(entry.getKey(), dictDatas);
        }
    }

    /**
     * 重新加载指定类型的字典缓存
     *
     * @param dictType 字典类型
     */
    private void reloadDictCache(String dictType) {
        List<SysDictData> dictDatas = sysDictConverter.toDictDataList(sysDictMapper.selectDataListByType(dictType));
        DictUtils.setDictCache(dictType, dictDatas);
    }

    /**
     * 判断是否字典类型节点
     *
     * @param parentId 父字典ID
     * @return true类型节点，false数据节点
     */
    private boolean isTypeNode(Long parentId) {
        return Objects.equals(parentId, SysDictMapper.TYPE_PARENT_ID);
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
     * 校验字典类型节点必填项与格式
     *
     * @param dictName 字典名称
     * @param dictType 字典类型
     */
    private void validateDictType(String dictName, String dictType) {
        if (StringUtils.isBlank(dictName)) {
            throw new ServiceException("字典名称不能为空");
        }
        if (StringUtils.isBlank(dictType)) {
            throw new ServiceException("字典类型不能为空");
        }
        if (!dictType.matches(DICT_TYPE_PATTERN)) {
            throw new ServiceException("字典类型必须以字母开头，且只能为（小写字母，数字，下划线）");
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
     * 校验字典类型是否唯一
     *
     * @param dictId   字典ID
     * @param dictType 字典类型
     */
    private void validateDictTypeUnique(Long dictId, String dictType) {
        SysDict dict = sysDictMapper.selectTypeByDictType(dictType);
        if (Objects.nonNull(dict) && ObjectUtils.notEqual(dict.getId(), dictId)) {
            throw new ServiceException("字典类型已存在");
        }
    }

    /**
     * 校验字典键值在同类型内是否唯一
     *
     * @param dictId    字典ID
     * @param dictType  字典类型
     * @param dictValue 字典键值
     */
    private void validateDictValueUnique(Long dictId, String dictType, String dictValue) {
        SysDict dict = sysDictMapper.selectDataByTypeAndValue(dictType, dictValue);
        if (Objects.nonNull(dict) && ObjectUtils.notEqual(dict.getId(), dictId)) {
            throw new ServiceException("字典键值在该字典类型内已存在");
        }
    }

}
