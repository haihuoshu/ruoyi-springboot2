package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.io.Serializable;

/**
 * 部门闭包表 sys_dept_closure
 * <p>
 * 记录部门层级闭包关系：一行表示 ancestor_id 是 descendant_id 的祖先，
 * depth 为两者层级差（0 为自身关系）。
 * <p>
 * (ancestor_id, descendant_id) 为复合主键，无独立主键与审计语义，
 * 故不继承 BaseEntity、不使用雪花ID。
 *
 * @author haihuoshu
 */
@Table(value = "sys_dept_closure")
@Data
public class SysDeptClosure implements Serializable {

    /**
     * 祖先部门ID
     */
    @Id(keyType = KeyType.None)
    private Long ancestorId;

    /**
     * 后代部门ID
     */
    @Id(keyType = KeyType.None)
    private Long descendantId;

    /**
     * 层级差（0为自身）
     */
    private Integer depth;

}
