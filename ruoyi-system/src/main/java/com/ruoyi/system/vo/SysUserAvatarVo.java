package com.ruoyi.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户头像上传结果Vo
 *
 * @author haihuoshu
 */
@Schema(description = "用户头像Vo")
@Data
public class SysUserAvatarVo implements Serializable {

    @Schema(description = "头像访问地址")
    private String imgUrl;

}