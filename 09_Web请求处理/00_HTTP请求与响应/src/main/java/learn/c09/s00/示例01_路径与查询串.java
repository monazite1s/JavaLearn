package learn.c09.s00;

import java.net.URI;

// 09.00 / 01　根目录执行 sh 脚本/运行.sh 09 00 01。
// 对照主例 请求与响应.java，这次只看“路径与查询串”。
public class 示例01_路径与查询串 {
    public static void main(String[] args) throws Exception {
        // 将路径、问号后的参数和服务端选择的分支分列记录。实际路由键由服务的实现决定，不能只比较完整地址字符串。

        // URI 将路径与查询串分开。这里的判断只比较路径，所以带查询串的根路径仍命中。换成未知路径才返回 404。
        // 把网址拆开，找出哪些变化会影响根路径匹配。
        for (String target : new String[]{"/", "/?q=java", "/books?q=java"}) {
            URI uri = URI.create("http://127.0.0.1" + target);
            System.out.printf("路径=%s，查询串=%s%n", uri.getPath(), uri.getRawQuery());
            // 对照真实响应，检验仅按路径判断的预测。
            var result = 请求与响应.request(target);
            System.out.println("预测命中=" + uri.getPath().equals("/") + "，状态码=" + result.statusCode());
        }
    }
}
