package com.ruoyi.common.mapstruct;

import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct核心配置接口
 * 统一管理所有映射器（Mapper）的全局配置，避免重复配置
 *
 * @author haihuoshu
 */
@SuppressWarnings("unused")
@MapperConfig(
        // 引入自定义的类型转换器
        uses = {
                LocalDateConverter.class,
                LocalDateTimeConverter.class,
        },
        // 忽略未映射的目标属性（避免编译警告/错误）
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        // 指定组件模型为Spring，生成的Mapper会被注册为Spring Bean
        componentModel = MappingConstants.ComponentModel.SPRING,
        // 忽略null值属性的映射（源对象属性为null时，不覆盖目标对象对应属性）
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CentralConfig {
}
