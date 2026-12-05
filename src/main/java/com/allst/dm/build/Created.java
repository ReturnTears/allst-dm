package com.allst.dm.build;

/**
 * Java中构造器模式中还需要多定义一个Builder类，这样做是不是多此一举？难道仅仅为了链式调用？这样设计的好处是啥？
 * 定义一个独立的 Builder 类绝非“多此一举”，其核心价值远不止实现链式调用。链式调用只是该模式在语法层面带来的直观表现，
 * 而引入独立 Builder 类的真正设计意图，是为了解决复杂对象构建过程中构造器臃肿、参数易错、状态不一致及扩展性差等根本性工程问题。
 * 结合 Java 语言特性与软件设计规范，独立 Builder 类的设计好处主要体现在以下四个核心维度：
 * 1. 彻底解耦“对象表示”与“构建过程”
 * 这是建造者模式最本质的设计价值。在没有独立 Builder 类时，对象的字段定义、校验逻辑、默认值处理以及最终实例化代码全部混杂在目标类的构造函数中，导致目标类职责过重。
 * 单一职责原则落地：独立 Builder 类将“如何一步步组装对象”的复杂算法从目标类中剥离出来。目标类（Product）只需保持纯粹的数据结构和不可变性约束，无需关心构建细节。
 * 支持多套构建流程：同一个 Builder 接口或基类可以派生出多个具体 Builder 实现，针对同一产品表示生成完全不同的内部结构。例如，构建 SQL 查询对象时，MySQL Builder 和 Oracle Builder 可以复用相同的链式调用步骤，但各自处理方言差异，而目标 SQL 对象本身无需包含任何数据库判断逻辑。
 * 2. 保障对象状态的完整性与不可变性
 * Java 构造函数无法原生支持“部分参数可选”或“强制校验后创建”的需求，而独立 Builder 类通过生命周期隔离完美解决了这一痛点。
 * 分阶段校验机制：Builder 在链式调用过程中允许字段处于“半成品”状态，但在最终的 build() 方法中可以执行全局一致性校验（如“开始时间必须早于结束时间”）。若校验失败则抛出异常，确保外部拿到的目标对象永远是合法状态，避免了传统 Setter 模式下对象可能长期处于非法中间态的风险。
 * 原生支持不可变对象：目标类可以声明为 final 且所有字段为 private final，仅通过 Builder 的 build() 方法一次性赋值。这种设计天然线程安全，且防止了对象创建后被意外篡改，是 Java 并发编程和函数式风格的基础要求。
 * 3. 规避 Java 构造函数重载的语言级缺陷
 * 虽然理论上可以用“重叠构造函数”或“JavaBean Setter”替代 Builder，但这两种方式在 Java 中存在无法克服的硬伤，独立 Builder 类正是为了填补这一语言空白而生。
 * 解决位置参数陷阱：当存在多个同类型参数的构造函数时（如 User(String, String, String)），调用者极易传错顺序且编译器无法检查。Builder 通过具名方法（.firstName().lastName().phone()）让每个参数语义自解释，从根本上消除了此类隐蔽错误。
 * 突破静态工厂方法的限制：虽然静态工厂方法也能命名，但当可选参数超过 4 个时，会组合爆炸出大量重载方法。独立 Builder 类将参数设置与对象创建分离，无论多少可选参数都只需一套 API，且能优雅地处理参数间的依赖关系（如某参数必须在另一参数之后设置）。
 * 4. 提供超越链式调用的架构扩展能力
 * 如果仅仅是为了链式调用，直接在目标类自身的方法中返回 this 即可实现，无需额外定义 Builder 类。独立类的存在是为了承载更高级的工程需求：
 * 构建过程的持久化与传输：Builder 对象本身是一个可序列化的状态快照。在分布式系统或工作流引擎中，可以将未完成的 Builder 对象存入数据库或消息队列，由其他服务或人工审核后再调用 build() 完成创建，这是目标类自身链式调用完全无法实现的场景。
 * 钩子方法与构建监控：独立 Builder 类可以在 build() 前后植入统一的横切关注点逻辑，如记录构建耗时、发送审计日志、触发缓存预热等。这些基础设施代码与业务字段设置彻底分离，符合开闭原则，后续增强无需修改目标类源码。
 * 指导重构决策：根据业界共识，只有当类拥有 4 个及以上可选参数 时才值得引入独立 Builder 类。对于简单对象，强行拆分反而增加认知负担。这一阈值本身就说明了独立 Builder 类是为“复杂度管理”而生的重型武器，而非简单的语法糖。
 */
public class Created {
    private final int val1;
    private final String val2;
    private final boolean val3;

    // 私有全参构造器，仅 Builder 可调用
    private Created(int val1, String val2, boolean val3) {
        this.val1 = val1;
        this.val2 = val2;
        this.val3 = val3;
    }

    @Override
    public String toString() {
        return "Created{" + "val1=" + val1 + ", val2='" + val2 + ", val3=" + val3 + '}';
    }

    public static Builder create() {
        return new Builder();
    }

    public static class Builder {
        private int val1;
        private String val2;
        private boolean val3 = false;   // 可提供默认值

        private Builder() {
        }

        public Builder val1(int val1) {
            this.val1 = val1;
            return this;
        }

        public Builder val2(String val2) {
            this.val2 = val2;
            return this;
        }

        public Builder val3(boolean val3) {
            this.val3 = val3;
            return this;
        }

        public Created build() {
            if (val2 == null || val2.trim().isEmpty()) {
                throw new IllegalStateException();
            }
            return new Created(val1, val2, val3);
        }
    }

    public static void main(String[] args) {
        Created created = Created.create()
                .val1(1)
                .val2("Test")
                .val3(false).build();
        System.out.println(created.toString());
    }
}
