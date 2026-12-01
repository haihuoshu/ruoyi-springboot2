package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Table;
import com.ruoyi.framework.mybatis.BaseEntity;
import com.ruoyi.framework.mybatis.UpdateOnDuplicate;
import lombok.Data;

/**
 * 配置表
 *
 * @author haihuoshu
 */
@Table(value = "sys_config")
@Data
public class SysConfig extends BaseEntity {

    /**
     * 配置名称
     */
    @UpdateOnDuplicate
    private String configName;
    /**
     * 配置键
     */
    private String configKey;
    /**
     * 配置值
     */
    @UpdateOnDuplicate
    private String configValue;
    /**
     * 系统内置（Y是 N否）
     */
    @UpdateOnDuplicate
    private String configType;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

}
