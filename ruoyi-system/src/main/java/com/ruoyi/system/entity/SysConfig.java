package com.ruoyi.system.entity;

import com.github.haihuoshu.framework.mybatis.BaseEntity;
import com.mybatisflex.annotation.Table;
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
    private String configName;
    /**
     * 配置键
     */
    private String configKey;
    /**
     * 配置值
     */
    private String configValue;
    /**
     * 系统内置（Y是 N否）
     */
    private String configType;
    /**
     * 备注
     */
    private String remark;

}
