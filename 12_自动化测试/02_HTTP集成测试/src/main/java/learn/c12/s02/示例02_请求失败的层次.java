package learn.c12.s02;


// 12.02 / 02　根目录执行 sh 脚本/运行.sh 12 02 02。
// 对照主例 接口联调.java，这次只看“请求失败的层次”。
public class 示例02_请求失败的层次 {
    public static void main(String[] args) throws Exception {
        // 对比 /double 与 /doubles。
        // 前者路径存在但缺少必填参数，返回 400，后者路由本身不匹配，返回 404。
        // 它们都没算出数字，却不应该给调用方同一种修复建议。

        // 请求命中 /double 后，缺少 n、格式有误或超出 int 范围会在参数绑定阶段产生 400。
        // 路径本身没有匹配时则会得到 404。
        // 对比缺少参数、参数越界和路由不存在的响应。
        try (var app = 接口联调.start()) {
            int port = 接口联调.port(app);
            for (String path : new String[]{"/double", "/double?n=2147483648", "/doubles?n=1"}) {
                var response = 接口联调.get(port, path);
                System.out.printf("%s → %d，类型=%s%n", path, response.statusCode(),
                    response.headers().firstValue("Content-Type").orElse("未指定"));
            }
        }
    }
}
