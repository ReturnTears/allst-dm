package com.allst.dm.command;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 命令模式主要应用于以下六大核心场景。
 * 1. 需要支持撤销（Undo）与重做（Redo）的交互式应用
 * 这是命令模式最经典、最广为人知的应用场景。
 * 典型领域：文本编辑器（如 Word、VS Code）、绘图软件（如 Photoshop）、IDE 的代码重构操作等。
 * 与你代码的对应：你的 CommandQueue 正是这一场景的标准实现。undo() 方法从 performedCommands 尾部取出命令并调用其 undo()，同时将其压入 undoneCommands；redo() 则反向执行。这种基于栈的结构天然支持多级撤销与重做。
 * 设计价值：将每个用户操作封装为对象，使其自带“正向执行”与“逆向恢复”的能力，避免了在业务逻辑中硬编码回滚流程。
 * 2. GUI 事件处理与动作解耦
 * 在图形界面开发中，命令模式用于将“触发器”与“业务逻辑”彻底分离。
 * 典型领域：Java Swing/AWT 中的按钮点击、菜单项选择、快捷键绑定；Web 前端的事件监听器等。
 * 与你代码的对应：虽然你的代码未直接展示 Receiver，但 Command 抽象类本身就是解耦的核心契约。UI 控件只需持有 Command 引用并在事件触发时调用 perform()，无需知道背后是保存文件、删除记录还是发送网络请求。
 * 设计价值：同一个命令实例可以无缝绑定到多个 UI 入口（如工具栏按钮 + 右键菜单 + Ctrl+S 快捷键），新增功能只需扩展具体命令类，完全符合开闭原则。
 * 3. 任务队列、异步调度与延迟执行
 * 当请求的执行时机不确定或需要排队处理时，命令模式可将“发起请求”与“实际执行”在时间维度上解耦。
 * 典型领域：线程池任务调度、消息中间件（MQ）消费端、后台批处理作业、网络 RPC 请求序列化等。
 * 与你代码的对应：你的 CommandQueue 本质上就是一个命令队列。perform() 方法不仅立即执行命令，还将其持久化到列表中，这意味着该队列未来可以轻松扩展出“暂停执行”、“定时执行”或“跨线程分发”等能力。
 * 设计价值：命令对象作为可传递、可存储的第一类公民，使得请求可以被排队、取消、超时控制甚至跨进程传输，这是普通方法调用无法实现的。
 * 4. 事务管理与原子性回滚
 * 在需要将一组操作视为单一逻辑单元的场景下，命令模式提供了统一的提交与回滚接口。
 * 典型领域：数据库事务、工作流引擎、分布式系统中的 Saga 模式、金融交易补偿机制等。
 * 与你代码的对应：你的 CommandQueue 稍作改造即可成为事务管理器。例如，可以将一系列 SQL 命令依次放入队列，全部成功则清空历史；若中途失败，则倒序遍历 performedCommands 执行 undo()，实现数据回滚。
 * 设计价值：上层业务只关心 commit/rollback，不写死每条操作的撤销细节。命令的 undo() 方法天然构成了事务回滚的最小执行单元。
 * 5. 日志记录、审计追踪与系统恢复
 * 由于命令对象封装了完整的动作语义与上下文参数，它天生适合被序列化和持久化。
 * 典型领域：操作审计日志、Event Sourcing（事件溯源）架构、系统崩溃后的状态重建、多端数据同步回放等。
 * 与你代码的对应：你的 performedCommands 列表就是一份内存级的操作日志。若将 Command 接口增加 serialize() 方法，这份日志便可写入磁盘或数据库。当系统重启时，只需按顺序重新执行这些命令，即可恢复到崩溃前的状态。
 * 设计价值：将隐式的方法调用转化为显式的、可追溯的对象记录，为系统提供了强大的可观测性与灾难恢复能力。
 * 6. 宏命令与组合操作
 * 命令模式支持通过组合模式将多个原子命令打包为一个复合命令，实现一键批量执行。
 * 典型领域：自动化脚本（如“一键部署”包含拉代码+编译+重启）、游戏技能连招、Photoshop 动作录制、CI/CD 流水线步骤分组等。
 * 与你代码的对应：虽然当前代码未体现，但 Command 抽象类天然是可扩展的。你可以轻松定义一个 MacroCommand extends Command，内部持有一个 List<Command>，其 perform() 遍历子命令执行，undo() 逆序遍历撤销。
 * 设计价值：复杂业务流程被拆解为可独立测试、可灵活编排的原子命令，极大提升了系统的可配置性与复用率。
 */
public class CommandQueue {
    private final List<Command> performedCommands = new CopyOnWriteArrayList<>();
    private final List<Command> undoneCommands = new CopyOnWriteArrayList<>();

    public void perform(Command cmd) {
        cmd.perform();
        performedCommands.add(cmd);
        undoneCommands.clear();
    }

    public boolean canUndo() {
        return !performedCommands.isEmpty();
    }

    public boolean canRedo() {
        return !undoneCommands.isEmpty();
    }

    public void undo() {
        Command cmd = performedCommands.remove(performedCommands.size() - 1);
        cmd.undo();
        undoneCommands.add(cmd);
    }

    public void redo() {
        Command cmd = undoneCommands.remove(undoneCommands.size() - 1);
        cmd.perform();
        performedCommands.add(cmd);
    }
}
