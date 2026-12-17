package learn.c09.s02;


// 09.02 / 02　根目录执行 sh 脚本/运行.sh 09 02 02。
// 对照主例 页面状态.java，这次只看“下载源码和浏览器状态”。
public class 示例02_下载源码和浏览器状态 {
    public static void main(String[] args) throws Exception {
        // 把 Network 里的 Response 和 Elements 里的当前 DOM 对照看。
        // Java HttpClient 拿到的是前者，不会替页面运行脚本。

        // 第二次下载带 count 参数的页面，返回的仍然是初始 HTML。
        // 比较两次正文只能验证服务端响应，Java 的 HTTP 客户端不会执行页面中的脚本。
        // 模拟两次下载，检查服务端是否记住浏览器里的次数。
        String first = 页面状态.request("/").body();
        String second = 页面状态.request("/?count=9").body();
        for (String html : new String[]{first, second}) {
            // 仅观察样例中的初始代码，实际点击需要用浏览器。
            html.lines().map(String::strip)
                .filter(line -> line.startsWith("<output") || line.startsWith("let clicks"))
                .forEach(System.out::println);
        }
        System.out.println("两份正文完全一致=" + first.equals(second));
    }
}
