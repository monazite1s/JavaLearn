package learn.c15.s02;


// 15.02 / 01　根目录执行 sh 脚本/运行.sh 15 02 01。
// 对照主例 请求转发.java，这次只看“直连和经过网关”。
public class 示例01_直连和经过网关 {
    public static void main(String[] args) throws Exception {
        // 同一个 /private，直连 200 而经网关 404。
        // 后端已经能响应它，优先检查入口规则有没有选中目标。
        // 再以 /api/books 两种方式均为 200 作为对照，可以排除所有地址都配错的猜测。

        // 分别直连后端和经过网关。/api/books 两边均得到 200。
        // /private 没有对应网关路由，后端可达并不表示网关公开了这个路径。
        // 固定路径，只改变请求入口，定位 404 来自哪一层。
        请求转发.withServers((gateway, backend) -> {
            for (String path : new String[]{"/api/books", "/private"}) {
                var direct = 请求转发.get(backend, path);
                var forwarded = 请求转发.get(gateway, path);
                System.out.printf("%s 直连=%d，网关=%d%n", path, direct.statusCode(), forwarded.statusCode());
            }
            return null;
        });
    }
}
