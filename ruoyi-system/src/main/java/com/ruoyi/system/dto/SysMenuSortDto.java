package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Schema(description = "菜单排序Dto")
@Data
public class SysMenuSortDto implements Serializable {

    @Schema(description = "排序项列表")
    @NotEmpty(message = "排序项不能为空")
    @Valid
    private List<Item> items;

    @Schema(description = "菜单排序项")
    @Data
    public static class Item implements Serializable {

        @Schema(description = "菜单ID")
        @NotNull(message = "菜单ID不能为空")
        private Long id;

        @Schema(description = "显示顺序")
        @NotNull(message = "显示顺序不能为空")
        private Integer orderNum;

    }

}