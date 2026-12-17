package learn.c09.s01;


// 09.01 / 02　根目录执行 sh 脚本/运行.sh 09 01 02。
// 对照主例 请求参数.java，这次只看“路由和参数校验”。
public class 示例02_路由和参数校验 {
    public static void main(String[] args) throws Exception {
        // 先固定合法的 name，只改末尾斜线，再固定路径只改 name。
        // 前一组改变能否匹配到 Servlet，后一组改变 doGet 里的校验结果。
        // 如果两者一起改，看到 404 也不能确认校验逻辑是否正确。

        // 这里用精确映射 /hello。/hello/ 多了一个斜线，容器直接返回 404。
        // 匹配成功后才进 doGet，此处才有机会对空姓名返回 400。
        // 固定参数，切换路径，找出先判断地址还是先校验姓名。
        for (String route : new String[]{"/hello", "/hello/"}) {
            for (String query : new String[]{"?name=Ada", "?name="}) {
                var response = 请求参数.requestPath(route + query);
                String stage = switch (response.statusCode()) {
                    case 200 -> "成功进入问候分支";
                    case 400 -> "已进入 doGet，参数不合格";
                    case 404 -> "没有匹配的映射";
                    default -> "其他结果";
                };
                System.out.println(route + query + " → " + response.statusCode() + " " + stage);
            }
        }
    }
}
