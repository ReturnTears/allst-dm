package com.allst.dm.observer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 观察者模式的本质作用是定义对象间一对多的依赖关系，使多个观察者对象在目标状态变化时自动收到通知并更新。
 */
public class Observable {
    // 写时复制列表，读多写少场景性能最优
    private final List<EventListener<?>> listeners = new CopyOnWriteArrayList<>();

    public void addListener(EventListener<?> listener) {
        listeners.add(listener);
    }

    public void removeListener(EventListener<?> listener) {
        listeners.remove(listener);
    }

    public void fireEvent(Map<String, Object> metadata) {
        for (EventListener e : listeners) {
            try {
                e.onEvent(metadata);
            } catch (Exception ex) {
                // log.error("Listener {} failed", e.getClass().getName(), ex);
                // 继续通知下一个监听器，不中断广播
            }
        }
    }
}
