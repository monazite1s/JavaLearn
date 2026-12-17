package learn.c11.s01;


// 11.01 / 02　根目录执行 sh 脚本/运行.sh 11 01 02。
// 对照主例 图书接口.java，这次只看“路径变量的类型转换”。
public class 示例02_路径变量的类型转换 {
    public static void main(String[] args) throws Exception {
        // -1 可以转换成 int，却找不到对应图书，得到 404。
        // one 无法解析，2147483648 超出 int 范围，这两次都在进入业务方法前返回 400。
        // 分界点是参数转换有没有成功。

        // 路径中的 01 可以转成整数 1，因此响应 JSON 中显示数字 1。
        // 字母不能转为整数时，Spring MVC 在调用控制器前就会拒绝请求。
        // 只改变路径变量，观察可转换和不可转换的输入。
        try (var app = 图书接口.start()) {
            int port = 图书接口.port(app);
            for (String segment : new String[]{"01", "-1", "one", "2147483648"}) {
                var response = 图书接口.get(port, "/books/" + segment);
                System.out.printf("输入=%s，HTTP=%d%n", segment, response.statusCode());
                if (response.statusCode() == 200) {
                    System.out.println("序列化后的整数=" + response.body());
                }
            }
        }
    }
}
