package learn.c15.s06;

import brave.Tracing;
import brave.propagation.TraceContext;
import java.util.HashMap;
import java.util.Map;

// 15.06　要把两段调用归在同一条 trace 下，发送方需要传递什么？
// 在项目根目录运行 sh 脚本/运行.sh 15 06。对应断言在 链路传播测试.java。

// 为什么两段日志有不同的 spanId，却属于同一次请求？
// 一次分布式调用形成一条 trace，内部每个操作是一段 span。
// traceId 用于把相关操作找回来，spanId 区分不同操作，parentId 记录由哪一段引出。
// 若页面同时请求两项数据，两段操作可能共享同一个父段，却各有自己的开始和结束时间。
//
// 这条链能帮助定位等待发生在哪一段。并行子段的耗时存在重叠，不能简单相加当作整个请求耗时。
// 追踪编号也不等于业务去重键，重试可能产生新的链。最终要在日志或持久化记录里保留恰当的关联信息。

public class 链路传播 {
    record Pair(TraceContext caller, TraceContext receiver) {}

    // 一次完整的调用过程称为 trace，其中每段有起止时间的操作称为 span。
    // trace ID 标识整条追踪，span ID 标识其中一段，parent ID 指向直接上游那一段。
    // 根操作没有父段。同一条追踪内可以有多个子操作共享一个父段，所以不能因为两个操作拥有相同 trace ID，
    // 就断言它们互为父子。
    static Pair trace(boolean forward) {
        try (var tracing = Tracing.newBuilder().localServiceName("checkout").build()) {
            var tracer = tracing.tracer();
            var caller = tracer.newTrace().name("checkout").start();
            try {
                Map<String, String> headers = new HashMap<>();
                var propagation = tracing.propagation();

                // forward 为真时，injector 调用 Map.put 将发送方上下文编码为 B3 头。
                // 第一个编号示例打印这张表，再把它复制一份，接收方仅从字符串恢复信息。
                if (forward) {
                    propagation.<Map<String, String>>injector(Map::put).inject(caller.context(), headers);
                }

                // Brave 在调用方把追踪上下文注入请求头，接收方提取后通过 nextSpan 创建下一段。
                // 在这里头字段用内存 Map 模拟。转发时两端 traceId 相同，接收方父编号等于调用方
                // spanId。关闭传播，业务仍可能成功，但接收方会从新链路开始。
                // extractor 通过 Map.get 读取头。
                // 接收方拿到上游的标识后，用 nextSpan 创建自己的操作。
                // 此时整条追踪编号相同，当前段编号不同，接收方的父段等于调用方的段编号。要证明父子关系，三项都值得核对。
                // 不把 caller 放进线程上下文，确保只能从 headers 取得父链路。
                var incoming = propagation.<Map<String, String>>extractor(Map::get).extract(headers);

                // forward 为假时，请求头为空。
                // 这里刻意没有把调用方设为当前线程的活动上下文，以免同线程执行掩盖传递失败。
                // 接收方只能开始一条新追踪，父段为空。业务方法仍然可以执行，但之后很难把两份日志串起来。
                var receiver = tracer.nextSpan(incoming).name("inventory").start();
                try {
                    return new Pair(caller.context(), receiver.context());
                } finally {
                    // 每次开始的操作都在 finally 中结束，内层先结束，外层随后结束。即使中途返回也要记录结束时间。
                    // 遗漏 finish 可能使观察结果里缺少某段操作，排查时不要只盯着请求头。
                    receiver.finish();
                }
            } finally {
                caller.finish();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        for (boolean forward : new boolean[]{true, false}) {
            var pair = trace(forward);
            System.out.printf("实验 传递请求头=%s，同一追踪=%s，发送方=%s，接收方=%s，父段=%s%n",
                forward, pair.caller().traceIdString().equals(pair.receiver().traceIdString()),
                pair.caller().spanIdString(), pair.receiver().spanIdString(), pair.receiver().parentIdString());
        }
    }

    // 自测　将复制后的请求头清空再提取。先判断提取结果中是否有上下文，再创建接收段，确认它不再携带原来的父编号。
}
