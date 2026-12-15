package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Schema(description = "在线用户批量强退Dto")
@Data
public class SysUserOnlineBatchLogoutDto implements Serializable {

    @Schema(description = "会话编号列表")
    @NotEmpty(message = "会话编号列表不能为空")
    private List<String> tokenIds;

}
