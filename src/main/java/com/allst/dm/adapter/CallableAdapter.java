package com.allst.dm.adapter;

import java.awt.event.ActionListener;
import java.util.Objects;

/**
 * 如果这个类的目的只是提供静态方法，那么创建对象本身是没有意义的。因此需要禁止实例化。
 * private CallableAdapter() {} 的核心作用是：
 * 禁止外部实例化该类
 * 明确表达这是一个工具类，不是面向对象的业务类
 * 避免用户误用 new CallableAdapter()
 * 顺带阻止子类继承该类
 */
public final class CallableAdapter {
    // 私有构造器的作用是阻断外部通过 new 创建对象
    private CallableAdapter() {
        //更严格的工具类写法通常会在私有构造器中抛异常
        //throw new AssertionError("Utility class should not be instantiated");
    }  // 工具类，禁止实例化

    /**
     * 将 Runnable 适配为 ActionListener
     *
     * @param runnable 要执行的任务，不能为 null
     * @return 事件监听器
     */
    public static ActionListener toActionListener(Runnable runnable) {
        Objects.requireNonNull(runnable, "runnable must not be null");
        return e -> runnable.run();
    }
}
