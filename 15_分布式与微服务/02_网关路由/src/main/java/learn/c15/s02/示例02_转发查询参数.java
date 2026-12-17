package learn.c15.s02;


// 15.02 / 02　根目录执行 sh 脚本/运行.sh 15 02 02。
// 对照主例 请求转发.java，这次只看“转发查询参数”。
public class 示例02_转发查询参数 {
    public static void main(String[] args) throws Exception {
        // 保留请求路径不变，只换查询字符串。这样可以单独判断路由命中之后查询参数是否仍然到达目标。

        // 保持 /api/books 不变，只改变问号后的参数。后端回显与直连一致，说明这条路由保留了查询串。
        // 保持路径不变，核对后端最终看到的查询串。
        请求转发.withServers((gateway, backend) -> {
            for (String query : new String[]{"?page=1", "?page=2&size=10"}) {
                String path = "/api/books" + query;
                String expected = 请求转发.get(backend, path).body();
                var actual = 请求转发.get(gateway, path);
                System.out.printf("后端回显=%s，与直连一致=%s%n", actual.body(), expected.equals(actual.body()));
            }
            return null;
        });
    }
}
