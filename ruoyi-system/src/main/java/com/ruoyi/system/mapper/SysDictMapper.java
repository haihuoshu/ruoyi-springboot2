package com.ruoyi.system.mapper;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysDict;
import com.ruoyi.system.query.SysDictQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysDictMapper extends BaseMapperPlus<SysDict> {

    /**
     * 字典类别节点的父ID
     */
    Long CATEGORY_PARENT_ID = 0L;

    /**
     * 构建字典列表查询条件
     * <p>
     * parentId 为空时查询字典类别节点，否则查询指定类别下的字典数据节点。
     *
     * @param query 字典查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysDictQuery query) {
        Long parentId = ObjectUtils.defaultIfNull(query.getParentId(), CATEGORY_PARENT_ID);

        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).eq(parentId)
                .and(SysDict::getDictName).like(query.getDictName(), StringUtils::isNotBlank)
                .and(SysDict::getDictCategory).like(query.getDictCategory(), StringUtils::isNotBlank)
                .and(SysDict::getDictLabel).like(query.getDictLabel(), StringUtils::isNotBlank)
                .and(SysDict::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(SysDict::getCreatedTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysDict::getCreatedTime).le(DateUtils.endOfDay(query.getEndDate()));

        if (ObjectUtils.notEqual(parentId, CATEGORY_PARENT_ID)) {
            wrapper.orderBy(SysDict::getDictSort).asc();
        } else {
            wrapper.orderBy(SysDict::getCreatedTime).desc();
        }
        return wrapper;
    }

    /**
     * 根据查询参数分页查询字典列表
     *
     * @param query 字典查询参数
     * @return 字典分页对象
     */
    default Page<SysDict> selectPageByQuery(SysDictQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query));
    }

    /**
     * 根据查询参数查询字典列表（不分页，用于导出）
     *
     * @param query 字典查询参数
     * @return 字典列表
     */
    default List<SysDict> selectListByQuery(SysDictQuery query) {
        return selectListByQuery(buildQueryWrapper(query));
    }

    /**
     * 查询所有字典类别节点
     *
     * @return 字典类别列表
     */
    default List<SysDict> selectCategoryList() {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).eq(CATEGORY_PARENT_ID)
                .orderBy(SysDict::getId).asc();

        return selectListByQuery(wrapper);
    }

    /**
     * 根据字典类别查询类别节点
     *
     * @param dictCategory 字典类别
     * @return 字典类别节点
     */
    default SysDict selectCategoryByDictCategory(String dictCategory) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).eq(CATEGORY_PARENT_ID)
                .and(SysDict::getDictCategory).eq(dictCategory);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据字典类别查询正常状态的字典数据（按排序升序）
     *
     * @param dictCategory 字典类别
     * @return 字典数据列表
     */
    default List<SysDict> selectDataListByCategory(String dictCategory) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).ne(CATEGORY_PARENT_ID)
                .and(SysDict::getDictCategory).eq(dictCategory)
                .and(SysDict::getStatus).eq(UserConstants.DICT_NORMAL)
                .orderBy(SysDict::getDictSort).asc();

        return selectListByQuery(wrapper);
    }

    /**
     * 查询所有正常状态的字典数据（用于加载缓存）
     *
     * @return 字典数据列表
     */
    default List<SysDict> selectAllDataList() {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).ne(CATEGORY_PARENT_ID)
                .and(SysDict::getStatus).eq(UserConstants.DICT_NORMAL)
                .orderBy(SysDict::getDictSort).asc();

        return selectListByQuery(wrapper);
    }

    /**
     * 根据字典类别和字典键值查询字典数据
     *
     * @param dictCategory  字典类别
     * @param dictValue 字典键值
     * @return 字典数据节点
     */
    default SysDict selectDataByCategoryAndValue(String dictCategory, String dictValue) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).ne(CATEGORY_PARENT_ID)
                .and(SysDict::getDictCategory).eq(dictCategory)
                .and(SysDict::getDictValue).eq(dictValue);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据父字典ID查询子节点
     *
     * @param parentId 父字典ID
     * @return 子节点列表
     */
    default List<SysDict> selectChildByParentId(Long parentId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).eq(parentId);

        return selectListByQuery(wrapper);
    }

    /**
     * 根据父字典ID统计子节点数
     *
     * @param parentId 父字典ID
     * @return 子节点数
     */
    default long countChildByParentId(Long parentId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDict::getParentId).eq(parentId);

        return selectCountByQuery(wrapper);
    }
}