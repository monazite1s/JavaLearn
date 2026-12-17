package learn.c15.s06;

import brave.Tracing;

// 15.06 / 02　根目录执行 sh 脚本/运行.sh 15 06 02。
// 对照主例 链路传播.java，这次只看“同一父段下的两个操作”。
public class 示例02_同一父段下的两个操作 {
    public static void main(String[] args) throws Exception {
        // 两个子操作从同一父段创建。它们的 traceId 和 parentId 应相同，自己的 spanId
        // 应不同。不要断言某个固定数字，运行一次就换一组标识，真正需要保持的只是这些关系。

        // stock 与 billing 都从同一个父上下文创建，因此 traceId 相同。
        // 每个操作有自己的 spanId，可以区分它们各自的耗时。
        // 用同一份父上下文先后创建两个子段，核对共同的追踪编号。
        try (var tracing = Tracing.newBuilder().localServiceName("checkout").build()) {
            var tracer = tracing.tracer();
            var root = tracer.newTrace().name("checkout").start();
            try {
                for (String name : new String[]{"stock", "billing"}) {
                    var child = tracer.newChild(root.context()).name(name).start();
                    try {
                        var context = child.context();
                        System.out.printf("%s 追踪=%s，当前段=%s，父段=%s%n", name,
                            context.traceIdString(), context.spanIdString(), context.parentIdString());
                    } finally {
                        child.finish();
                    }
                }
            } finally {
                root.finish();
            }
        }
    }
}
