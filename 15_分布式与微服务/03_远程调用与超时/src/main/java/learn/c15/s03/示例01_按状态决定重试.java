package learn.c15.s03;


// 15.03 / 01　根目录执行 sh 脚本/运行.sh 15 03 01。
// 对照主例 远程调用.java，这次只看“按状态决定重试”。
public class 示例01_按状态决定重试 {
    public static void main(String[] args) throws Exception {
        // 这份示例只对 503 多做一次尝试。/stock 成功即结束，/missing 的 404 不会触发重试。
        // 最大尝试次数为两次，包含最初请求。
        // 给幂等查询最多两次机会，只在第一次收到 503 时再试。
        for (String path : new String[]{"/stock", "/missing", "/busy"}) {
            for (int attempt = 1; attempt <= 2; attempt++) {
                String result = 远程调用.demo(path);
                System.out.printf("路径=%s，第%d次=%s%n", path, attempt, result);
                // 每次启动独立模拟服务。持续繁忙时仍要有明确上限。
                if (!result.equals("HTTP 503")) break;
            }
        }
    }
}
