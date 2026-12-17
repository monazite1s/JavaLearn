package learn.c16.s03;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

// 16.03 / 04　sh 脚本/运行.sh 16 03 04
// 优化前后各有 20 次入口请求。故意把两次耗时较长的成功换成 1 毫秒返回的拒绝。
// 目标是检验“P95 降了就可以发布”这一判断。下面的毫秒是固定样本，不是压测报告。
public class 示例04_快失败与成功率 {
    record Request(int millis, boolean ok) {}
    record Report(int allP95, long completed, int total) {}

    static Report report(boolean reject) {
        Stream<Request> regular = java.util.Collections.nCopies(18, new Request(2, true)).stream();
        List<Request> tail = java.util.Collections.nCopies(2, reject ? new Request(1, false) : new Request(40, true));
        var requests = Stream.concat(regular, tail.stream()).toList();
        int[] times = requests.stream().mapToInt(Request::millis).toArray();
        Arrays.sort(times);
        // 分母固定为入口的全部请求。若先过滤失败，两个版本的样本数量就已经不同。
        long successes = requests.stream().filter(Request::ok).count();
        return new Report(尾延迟分析.percentile(times, 0.95), successes, requests.size());
    }

    public static void main(String[] args) {
        System.out.println("原方案 " + report(false)); // 第 19 名要 40 毫秒，20 次成功
        System.out.println("快失败 " + report(true));  // 第 19 名只要 2 毫秒，18 次成功
        // 是否值得拒绝取决于不拒绝时会有多少请求一起失败。先核对业务成功率和资源压力，再做判断。
    }
}
