package learn.c15.s06;

import brave.Tracing;
import java.util.Map;
import java.util.TreeMap;

// 15.06 / 01　根目录执行 sh 脚本/运行.sh 15 06 01。
// 对照主例 链路传播.java，这次只看“检查传播请求头”。
public class 示例01_检查传播请求头 {
    public static void main(String[] args) throws Exception {
        // 头字段只负责携带上下文。它并不包含被调用方完整的耗时、日志和业务数据，
        // 完整链路还需要上报或记录各段信息。

        // Brave 用 injector 将当前上下文编码为 B3 请求头。
        // 接收方从这些字段提取追踪标识，日志关联靠的是传递的值，不能假定两个进程共享线程。
        // 查看 Brave 写入了哪些头，并从拷贝后的字符串表恢复上下文。
        try (var tracing = Tracing.newBuilder().localServiceName("checkout").build()) {
            var span = tracing.tracer().newTrace().name("order").start();
            try {
                var propagation = tracing.propagation();
                var headers = new TreeMap<String, String>();
                propagation.<Map<String, String>>injector(Map::put).inject(span.context(), headers);
                headers.forEach((key, value) -> System.out.println(key + "=" + value));
                var incoming = propagation.<Map<String, String>>extractor(Map::get).extract(Map.copyOf(headers));
                System.out.println("提取出的发送方编号=" + incoming.context().spanIdString());
            } finally {
                span.finish();
            }
        }
    }
}
