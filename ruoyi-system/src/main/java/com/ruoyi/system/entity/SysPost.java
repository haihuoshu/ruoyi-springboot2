package com.ruoyi.system.entity;

import com.github.haihuoshu.framework.mybatis.BaseEntity;
import com.github.haihuoshu.framework.mybatis.UpdateOnDuplicate;
import com.mybatisflex.annotation.Table;
import lombok.Data;

/**
 * 岗位表
 *
 * @author haihuoshu
 */
@Table(value = "sys_post")
@Data
public class SysPost extends BaseEntity {

    /**
     * 岗位编码
     */
    @UpdateOnDuplicate
    private String postCode;
    /**
     * 岗位名称
     */
    @UpdateOnDuplicate
    private String postName;
    /**
     * 显示顺序
     */
    @UpdateOnDuplicate
    private Integer postSort;
    /**
     * 状态（0正常 1停用）
     */
    @UpdateOnDuplicate
    private String status;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

}