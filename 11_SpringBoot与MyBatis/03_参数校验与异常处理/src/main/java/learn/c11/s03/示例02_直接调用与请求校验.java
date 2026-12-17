package learn.c11.s03;


// 11.03 / 02　根目录执行 sh 脚本/运行.sh 11 03 02。
// 对照主例 请求校验.java，这次只看“直接调用与请求校验”。
public class 示例02_直接调用与请求校验 {
    public static void main(String[] args) throws Exception {
        // 直接调用只是传入一个 Form 对象。经 HTTP 调用时，Spring MVC 先反序列化请求体，
        // 再根据 @Valid 校验字段，失败时不会进入 submit 的方法体。
        // 同样的空白值，分别走 Java 方法和 MVC 的校验流程。
        var controller = new 请求校验();
        String answer = controller.submit(new 请求校验.Form(" "));
        System.out.println("直接调用=[" + answer + "]");
        try (var app = 请求校验.start()) {
            var response = 请求校验.post(请求校验.port(app), "{\"name\":\" \"}");
            System.out.printf("HTTP 调用=%d [%s]%n", response.statusCode(), response.body());
        }
    }
}
