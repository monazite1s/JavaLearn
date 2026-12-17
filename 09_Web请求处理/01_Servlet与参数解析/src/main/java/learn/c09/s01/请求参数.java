package learn.c09.s01;

import java.net.*;
import java.net.http.*;
import java.time.Duration;
import org.apache.catalina.startup.Tomcat;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Comparator;

// 09.01　路径多一个斜线和姓名缺失，为什么分别得到 404 与 400？
// 在项目根目录运行 sh 脚本/运行.sh 09 01。对应断言在 请求参数测试.java。

// 同样没拿到名字，为什么一个 404，一个 400？
// 容器先把收到的 HTTP 报文变成请求与响应对象，再按映射找到 Servlet。
// 这里注册的是精确路径 /hello，末尾多一个斜线就可能根本到不了 Greeting。
// 路径命中后，继承的 service 才根据 GET 选择 doGet。排查时先问断点能不能命中。
//
// 对 A+B&C，要编码的是参数值。表单风格的查询参数解析可能把裸加号当成空格，& 则用来分隔参数。
// 先编码得到 A%2BB%26C，再拼到 name= 后面。服务端拿到解析后的值时无需再解码一次。
// 设置响应编码应早于取得 Writer。

// 收到 GET /hello?name=Ada 后，Tomcat 先按路径找到实例，
// 继承来的 HttpServlet.service 根据方法选择 doGet。
// 此时 req 已经是解析好的请求，resp 用来组织响应。
// 把断点打在 getParameter 这一行，再试 /other，就能观察到后者根本没有执行这里的代码。
public class 请求参数 {
    static HttpResponse<String> get(int port, String path) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + path);
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    // 手动演算 name == null || name.isBlank()。
    // 没有 name 时取到 null，左边成立，右边不会执行。写成 ?name= 会得到空字符串。
    // 写成 ?name=%20 则会解码成一个空格。后两种都被 isBlank 拦住。
    // 若把判断顺序对调，缺参数时先调用空引用的方法，就会引入服务器异常。
    static class Greeting extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            // doGet 从当前请求取 name。没有这个参数可能得到 null，写了 name=
            // 却没有内容则可能是空串。示例把无效姓名当成 400。这和容器找不到入口是两类失败。
            // 姓名放在局部变量里，让不同请求各用各的值。若改为实例字段，一个共享 Servlet
            // 可能把两个人的请求混在一起。
            // 同一个 Servlet 可处理多个请求，姓名只放在本次方法的局部变量中。
            String name = req.getParameter("name");
            resp.setContentType("text/plain;charset=UTF-8");
            if (name == null || name.isBlank()) {
                resp.setStatus(400);
                return;
            }
            resp.getWriter().print("Hello " + name);
        }
    }

    // 通过检查后，先声明文本编码，再向 writer 写问候。姓名存放在方法局部变量中。
    // 实际运行的容器可以让多个请求同时调用一个实例，如果把姓名存进实例字段，后到的请求可能覆盖前一个人的数据。
    // 这里为了让每次实验都能独立清理，requestPath 在返回前会停止容器并删除自己的临时目录。
    static HttpResponse<String> request(String query) throws Exception {
        return requestPath("/hello" + query);
    }

    static HttpResponse<String> requestPath(String path) throws Exception {
        var base = Files.createTempDirectory("servlet-demo");
        var tomcat = new Tomcat();
        tomcat.setBaseDir(base.toString());
        tomcat.setPort(0);
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        var ctx = tomcat.addContext("", base.toString());
        Tomcat.addServlet(ctx, "hello", new Greeting());
        // URL 先匹配映射，再由 HttpServlet 根据 GET 选择 doGet。
        ctx.addServletMappingDecoded("/hello", "hello");
        try {
            tomcat.start();
            return get(tomcat.getConnector().getLocalPort(), path);
        } finally {
            tomcat.stop();
            tomcat.destroy();
            // 只清理本次创建的临时目录，先删除子项。
            try (var paths = Files.walk(base)) {
                for (var entry : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(entry);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        // 编码查询参数的值，保留路径和问号等结构字符。
        String encoded = URLEncoder.encode("小 林", java.nio.charset.StandardCharsets.UTF_8);
        for (String path : new String[]{"/hello?name=Ada", "/hello?name=" + encoded,
                "/hello", "/hello?name=%20", "/other?name=Ada"}) {
            var response = requestPath(path);
            // 容器的默认 404 页面较长，只展示是否有路由匹配。
            System.out.printf("实验 GET %s → %d [%s]%n", path, response.statusCode(),
                response.statusCode() == 404 ? "未匹配到 Servlet" : response.body());
        }
    }

    // 自测　将 A+B 交给 URLEncoder 编码，检查返回的姓名。
    // 编码后应收到加号，直接传 ?name=A+B 则会收到空格。
}
