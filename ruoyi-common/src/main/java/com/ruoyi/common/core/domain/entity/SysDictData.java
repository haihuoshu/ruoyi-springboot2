package com.ruoyi.common.core.domain.entity;

import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 字典数据缓存模型（对应 sys_dict 数据节点，供 DictUtils 缓存与 Excel 字典转换使用）
 *
 * @author ruoyi
 */
@Setter
public class SysDictData extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 字典编码 */
    @Getter
    private Long dictCode;

    /** 字典排序 */
    @Getter
    private Long dictSort;

    /** 字典标签 */
    private String dictLabel;

    /** 字典键值 */
    private String dictValue;

    /**
     * 字典类别
     */
    private String dictCategory;

    /** 样式属性（其他样式扩展） */
    private String cssClass;

    /** 表格字典样式 */
    @Getter
    private String listClass;

    /** 是否默认（Y是 N否） */
    @Getter
    private String isDefault;

    /** 状态（0正常 1停用） */
    @Getter
    private String status;

    @NotBlank(message = "字典标签不能为空")
    @Size(max = 100, message = "字典标签长度不能超过100个字符")
    public String getDictLabel()
    {
        return dictLabel;
    }

    @NotBlank(message = "字典键值不能为空")
    @Size(max = 100, message = "字典键值长度不能超过100个字符")
    public String getDictValue()
    {
        return dictValue;
    }

    @NotBlank(message = "字典类别不能为空")
    @Size(max = 100, message = "字典类别长度不能超过100个字符")
    public String getDictCategory() {
        return dictCategory;
    }

    @Size(max = 100, message = "样式属性长度不能超过100个字符")
    public String getCssClass()
    {
        return cssClass;
    }

    public boolean getDefault()
    {
        return UserConstants.YES.equals(this.isDefault);
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("dictCode", getDictCode())
            .append("dictSort", getDictSort())
            .append("dictLabel", getDictLabel())
            .append("dictValue", getDictValue())
                .append("dictCategory", getDictCategory())
            .append("cssClass", getCssClass())
            .append("listClass", getListClass())
            .append("isDefault", getIsDefault())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
