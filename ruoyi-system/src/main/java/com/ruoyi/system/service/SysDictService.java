package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.dto.SysDictCreateDto;
import com.ruoyi.system.dto.SysDictUpdateDto;
import com.ruoyi.system.query.SysDictQuery;
import com.ruoyi.system.vo.SysDictVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 字典表 服务层
 *
 * @author haihuoshu
 */
public interface SysDictService {

    /**
     * 分页查询字典数据列表（仅数据节点）
     *
     * @param query 字典查询参数
     * @return 字典数据分页对象
     */
    Page<SysDictVo> pageDict(@Valid SysDictQuery query);

    /**
     * 分页查询字典类别列表（仅类别节点）
     *
     * @param query 字典查询参数
     * @return 字典类别分页对象
     */
    Page<SysDictVo> pageDictCategory(@Valid SysDictQuery query);

    /**
     * 查询字典类别列表（不分页，用于导出）
     *
     * @param query 字典查询参数
     * @return 字典类别列表
     */
    List<SysDictVo> listDict(SysDictQuery query);

    /**
     * 查询字典信息
     *
     * @param dictId 字典ID
     * @return 字典信息
     */
    SysDictVo getDict(Long dictId);

    /**
     * 根据字典类别查询字典数据（优先读缓存）
     *
     * @param dictCategory 字典类别
     * @return 字典数据列表
     */
    List<SysDictVo> getDictDataByCategory(String dictCategory);

    /**
     * 查询所有字典类别（用于选择框）
     *
     * @return 字典类别列表
     */
    List<SysDictVo> listDictCategoryAll();

    /**
     * 新增字典
     *
     * @param dto 字典信息
     * @return 字典数据列表
     */
    List<SysDictVo> createDict(@Valid SysDictCreateDto dto);

    /**
     * 修改字典
     *
     * @param dto 字典信息
     * @return 字典数据列表
     */
    List<SysDictVo> updateDict(@Valid SysDictUpdateDto dto);

    /**
     * 删除字典
     *
     * @param dictIds 需要删除的字典ID
     */
    void deleteDict(List<Long> dictIds);

    /**
     * 刷新字典缓存
     */
    void refreshDictCache();

}
