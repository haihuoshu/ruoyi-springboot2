package com.ruoyi.framework.listener;

import com.ruoyi.common.event.CacheChangeEvent;
import com.ruoyi.common.utils.CacheUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 缓存变更监听器
 * <p>
 * 事务提交后（AFTER_COMMIT）执行缓存维护：事务回滚时不触发，保证业务数据与缓存一致；
 * 无事务上下文时立即执行（fallbackExecution）。同一事务内多个事件按发布顺序依次消费。
 * 缓存维护失败仅记录日志，不影响业务提交结果。
 *
 * @author haihuoshu
 */
@Component
public class CacheChangeListener {

    private static final Logger log = LoggerFactory.getLogger(CacheChangeListener.class);

    /**
     * 消费缓存变更事件
     *
     * @param event 缓存变更事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onCacheChange(CacheChangeEvent event) {
        try {
            switch (event.getOperation()) {
                case PUT:
                    CacheUtils.put(event.getCacheName(), event.getKey(), event.getValue());
                    break;
                case EVICT:
                    CacheUtils.evict(event.getCacheName(), event.getKey());
                    break;
                case EVICT_ALL:
                    CacheUtils.clear(event.getCacheName());
                    break;
                default:
                    log.warn("缓存维护失败：未知操作类型[{}]", event.getOperation());
            }
        } catch (Exception e) {
            log.error("缓存维护失败 cacheName=[{}] key=[{}] operation=[{}]", event.getCacheName(),
                    event.getKey(), event.getOperation(), e);
        }
    }

}
