package com.github.haihuoshu.framework.redis;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.redisson.client.codec.StringCodec;
import org.redisson.client.protocol.Decoder;
import org.redisson.client.protocol.Encoder;
import org.redisson.codec.JsonJacksonCodec;

/**
 * 基于 Redisson {@link JsonJacksonCodec} 的 JSON codec。
 * <p>
 * 保留 Redisson 自带的类型信息写入/解析能力（可将缓存值还原为 {@code List<SysDict>} 等具体实体类型，
 * 并正确处理顶层 {@link Long} 等类型），同时：
 * <ul>
 *     <li>注册 {@link JavaTimeModule} 并关闭时间戳数组输出，支持实体中的 {@code LocalDateTime} 等时间类型；</li>
 *     <li>覆写 {@link #createPolymorphicTypeValidator()} 收窄 Jackson 多态反序列化白名单，
 *     仅允许项目包及运行期必需的 JDK 集合/时间/数值/包装类型；</li>
 *     <li>map 的 field key 使用 UTF-8 字符串（与历史缓存 field key 保持一致）。</li>
 * </ul>
 *
 * @author haihuoshu
 */
public class RedisJsonJacksonCodec extends JsonJacksonCodec {

    /**
     * 允许反序列化的子类型白名单：项目类 + 缓存/实体序列化必需的 JDK 类型。
     * 不放开整个 {@code java.lang}、{@code java} 或第三方包，避免 Jackson 多态反序列化被利用。
     */
    private static final PolymorphicTypeValidator POLYMORPHIC_TYPE_VALIDATOR = BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("com.ruoyi.")
            .allowIfSubType("java.time.")
            .allowIfSubType("java.math.")
            // 常用集合与 Map 实现
            .allowIfSubType("java.util.ArrayList")
            .allowIfSubType("java.util.LinkedList")
            .allowIfSubType("java.util.Vector")
            .allowIfSubType("java.util.Stack")
            .allowIfSubType("java.util.Arrays$ArrayList")
            .allowIfSubType("java.util.HashMap")
            .allowIfSubType("java.util.LinkedHashMap")
            .allowIfSubType("java.util.TreeMap")
            .allowIfSubType("java.util.Hashtable")
            .allowIfSubType("java.util.IdentityHashMap")
            .allowIfSubType("java.util.WeakHashMap")
            .allowIfSubType("java.util.EnumMap")
            .allowIfSubType("java.util.HashSet")
            .allowIfSubType("java.util.LinkedHashSet")
            .allowIfSubType("java.util.TreeSet")
            .allowIfSubType("java.util.EnumSet")
            .allowIfSubType("java.util.Collections$")
            .allowIfSubType("java.util.concurrent.ConcurrentHashMap")
            .allowIfSubType("java.util.concurrent.ConcurrentSkipListMap")
            .allowIfSubType("java.util.concurrent.ConcurrentSkipListSet")
            .allowIfSubType("java.util.concurrent.CopyOnWriteArrayList")
            .allowIfSubType("java.util.concurrent.CopyOnWriteArraySet")
            .allowIfSubType("java.util.concurrent.ConcurrentLinkedQueue")
            // 常用 JDK 值类型
            .allowIfSubType("java.util.Date")
            .allowIfSubType("java.util.UUID")
            // 包装类型与标量
            .allowIfSubType(String.class)
            .allowIfSubType(Long.class)
            .allowIfSubType(Integer.class)
            .allowIfSubType(Short.class)
            .allowIfSubType(Byte.class)
            .allowIfSubType(Double.class)
            .allowIfSubType(Float.class)
            .allowIfSubType(Boolean.class)
            .allowIfSubType(Character.class)
            .allowIfSubTypeIsArray()
            .build();

    public static final RedisJsonJacksonCodec INSTANCE = new RedisJsonJacksonCodec();

    public RedisJsonJacksonCodec() {
        super(createObjectMapper());
    }

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 仅按字段序列化，避免把 isXxx() 计算属性写入缓存（如 LoginUser 的账户状态、SysUser.isAdmin()）
        mapper.setVisibility(mapper.getSerializationConfig().getDefaultVisibilityChecker()
                .withFieldVisibility(JsonAutoDetect.Visibility.ANY)
                .withGetterVisibility(JsonAutoDetect.Visibility.NONE)
                .withIsGetterVisibility(JsonAutoDetect.Visibility.NONE)
                .withSetterVisibility(JsonAutoDetect.Visibility.NONE)
                .withCreatorVisibility(JsonAutoDetect.Visibility.NONE));
        return mapper;
    }

    @Override
    protected PolymorphicTypeValidator createPolymorphicTypeValidator() {
        return POLYMORPHIC_TYPE_VALIDATOR;
    }

    @Override
    public Encoder getMapKeyEncoder() {
        return StringCodec.INSTANCE.getValueEncoder();
    }

    @Override
    public Decoder<Object> getMapKeyDecoder() {
        return StringCodec.INSTANCE.getValueDecoder();
    }
}
