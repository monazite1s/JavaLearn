package learn.c11.s01;


// 11.01 / 01　根目录执行 sh 脚本/运行.sh 11 01 01。
// 对照主例 图书接口.java，这次只看“控制器的返回对象”。
public class 示例01_控制器的返回对象 {
    public static void main(String[] args) throws Exception {
        // 这里直接调用普通 Java 方法。可以验证数字 1 和 2 的分支，却传不进字符串 abc。
        // 这个限制正好说明为什么下一例必须发 HTTP。

        // controller.book 方法根据 id 参数查询图书，id=1 时返回成功响应对象且包含正文，
        // id=2 不存在则返回 404 状态码且无正文。
        // 直接传入整数，检查控制器返回的 Java 对象。
        var controller = new 图书接口();
        for (int id : new int[]{1, 2}) {
            var result = controller.book(id);
            System.out.printf("编号=%d，状态=%d，存在正文=%s%n",
                id, result.getStatusCode().value(), result.hasBody());
            if (result.hasBody()) {
                System.out.println("记录中的书名=" + result.getBody().title());
            }
        }
    }
}
