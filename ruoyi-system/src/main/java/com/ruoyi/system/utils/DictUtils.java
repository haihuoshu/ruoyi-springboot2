package com.ruoyi.system.utils;

import com.github.haihuoshu.framework.redis.CacheConstants;
import com.github.haihuoshu.framework.redis.CacheEventUtils;
import com.github.haihuoshu.framework.redis.CacheUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysDict;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 字典工具类
 *
 * @author ruoyi
 */
public class DictUtils {
    /**
     * 分隔符
     */
    public static final String SEPARATOR = ",";

    /**
     * 设置字典缓存（发布缓存变更事件，事务提交后或无事务时立即生效）
     *
     * @param key       参数键
     * @param dictDatas 字典数据列表
     */
    public static void setDictCache(String key, List<SysDict> dictDatas) {
        CacheEventUtils.put(CacheConstants.SYS_DICT_CACHE_NAME, key, dictDatas);
    }

    /**
     * 获取字典缓存
     *
     * @param key 参数键
     * @return dictDatas 字典数据列表
     */
    public static List<SysDict> getDictCache(String key) {
        return CacheUtils.get(CacheConstants.SYS_DICT_CACHE_NAME, key);
    }

    /**
     * 根据字典类别和字典值获取字典标签
     *
     * @param dictCategory 字典类别
     * @param dictValue    字典值
     * @param separator    分隔符
     * @return 字典标签
     */
    public static String getDictLabel(String dictCategory, String dictValue, String separator) {
        List<SysDict> datas = getDictCache(dictCategory);
        if (StringUtils.isNull(datas) || StringUtils.isEmpty(dictValue)) {
            return StringUtils.EMPTY;
        }
        Map<String, String> dictMap = datas.stream().collect(HashMap::new, (map, dict) -> map.put(dict.getDictValue(), dict.getDictLabel()), Map::putAll);
        if (!StringUtils.contains(dictValue, separator)) {
            return dictMap.getOrDefault(dictValue, StringUtils.EMPTY);
        }
        StringBuilder labelBuilder = new StringBuilder();
        for (String seperatedValue : dictValue.split(separator)) {
            if (dictMap.containsKey(seperatedValue)) {
                labelBuilder.append(dictMap.get(seperatedValue)).append(separator);
            }
        }
        return StringUtils.removeEnd(labelBuilder.toString(), separator);
    }

    /**
     * 根据字典类别和字典标签获取字典值
     *
     * @param dictCategory 字典类别
     * @param dictLabel    字典标签
     * @param separator    分隔符
     * @return 字典值
     */
    public static String getDictValue(String dictCategory, String dictLabel, String separator) {
        List<SysDict> datas = getDictCache(dictCategory);
        if (StringUtils.isNull(datas) || StringUtils.isEmpty(dictLabel)) {
            return StringUtils.EMPTY;
        }
        Map<String, String> dictMap = datas.stream().collect(HashMap::new, (map, dict) -> map.put(dict.getDictLabel(), dict.getDictValue()), Map::putAll);
        if (!StringUtils.contains(dictLabel, separator)) {
            return dictMap.getOrDefault(dictLabel, StringUtils.EMPTY);
        }
        StringBuilder valueBuilder = new StringBuilder();
        for (String seperatedValue : dictLabel.split(separator)) {
            if (dictMap.containsKey(seperatedValue)) {
                valueBuilder.append(dictMap.get(seperatedValue)).append(separator);
            }
        }
        return StringUtils.removeEnd(valueBuilder.toString(), separator);
    }

    /**
     * 根据字典类别获取字典所有标签
     *
     * @param dictCategory 字典类别
     * @return 字典值
     */
    public static String getDictLabels(String dictCategory) {
        StringBuilder propertyString = new StringBuilder();
        List<SysDict> datas = getDictCache(dictCategory);
        if (StringUtils.isNull(datas)) {
            return StringUtils.EMPTY;
        }
        for (SysDict dict : datas) {
            propertyString.append(dict.getDictLabel()).append(SEPARATOR);
        }
        return StringUtils.stripEnd(propertyString.toString(), SEPARATOR);
    }

    /**
     * 删除指定字典缓存（发布缓存变更事件）
     *
     * @param key 字典键
     */
    public static void removeDictCache(String key) {
        CacheEventUtils.evict(CacheConstants.SYS_DICT_CACHE_NAME, key);
    }

    /**
     * 清空字典缓存（发布缓存变更事件）
     */
    public static void clearDictCache() {
        CacheEventUtils.evictAll(CacheConstants.SYS_DICT_CACHE_NAME);
    }

}
