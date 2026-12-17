package learn.c11.s01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.context.ConfigurableApplicationContext;

// 11.01　路径参数能转成 int 却查不到记录，与根本无法转成 int 有何区别？
// 在项目根目录运行 sh 脚本/运行.sh 11 01。对应断言在 图书接口测试.java。

// 前端收到的 JSON 从哪里来？
// HTTP 报文先由服务器接收。Spring MVC 的 DispatcherServlet 找到与
// GET 和 /books/{id} 匹配的方法，将路径片段转换成参数声明的 int。
// 若传入 abc，转换阶段就会失败，控制器方法体来不及执行。路径根本没匹配和路径匹配后类型错误要分开查。
//
// 用三个值定位边界。1 进入方法，返回 200 和图书数据。
// 2 也进入方法，但没有对应图书，返回 404。abc 不能转换到 int，通常得到 400。
// 测试 404 时还要确认是业务没有数据，还是请求拼错了路径。

// 接下来再加上注解。@RestController 表明返回的内容要写进 HTTP 响应。
// @GetMapping 用路径模板匹配请求，其中大括号占据一个路径段。
// @PathVariable 把这个位置的文本绑定到参数 id。
// 先别急着看 JSON，在方法第一行设断点，依次发送三次请求，注意断点实际只会命中两次。
@SpringBootApplication
@RestController
public class 图书接口 {
    record Book(int id, String title) {}

    // 请求 /books/1 时，字符串能转换为整数。控制器返回记录，消息转换器把它编码为 JSON。
    // 客户端看见的双引号和花括号是在这一层生成的，直接调用记录的 toString 并不会得到同样的文本。
    // 先在方法体停断点。/books/2 能进入这个方法，/books/abc 在方法调用前就因 int
    // 转换失败被拒绝。
    @GetMapping("/books/{id}")
    public ResponseEntity<Book> book(@PathVariable("id") int id) {
        // @RestController 让返回对象参与响应体处理。
        // 在本例的 JSON 请求中，ResponseEntity 决定状态与正文，消息转换器把 Book 的
        // id、title 写成 JSON。Java 方法返回的是对象，客户端读到的是字节经过解码和 JSON
        // 解析后的结果。单独 new 图书接口 再调用 book 并没有覆盖这些中间步骤。
        // 到达这里时，路径文本已经转换为 int，业务只判断书是否存在。
        return id == 1 ? ResponseEntity.ok(new Book(id, "Java")) : ResponseEntity.notFound().build();
    }

    static ConfigurableApplicationContext start() {
        // 每次选择空闲端口，关闭上下文时一并关闭服务器。
        return SpringApplication.run(图书接口.class, "--server.address=127.0.0.1", "--server.port=0");
    }

    static int port(ConfigurableApplicationContext context) {
        return context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
    }

    static HttpResponse<String> get(int port, String path) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + path);
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    public static void main(String[] args) throws Exception {
        try (var context = start()) {
            int port = port(context);

            // 请求 /books/abc 时，路径形式仍能匹配，但是不能把 abc 交给整数形参。
            // 框架在调用控制器前就会给出 400。即使一串字符全是数字，超出 int 范围也会失败。
            // 三个请求走同一个服务器，依次观察正常、资源不存在和转换失败。
            for (String path : new String[]{"/books/1", "/books/2", "/books/abc"}) {
                // 请求 /books/2 时，路径和类型都符合要求，方法正常执行，由业务判断返回 404。
                // 客户端应该先读状态再决定能否把正文当作一本书。
                var response = get(port, path);
                System.out.printf("实验 GET %s → %d，类型=%s%n", path, response.statusCode(),
                    response.headers().firstValue("Content-Type").orElse("未指定"));
                if (response.statusCode() == 200) {
                    System.out.println("实验 JSON 正文=" + response.body());
                }
            }
        }
    }

    // 自测　添加编号为二的图书，把缺失样本改为三。
    // 观察前两本的 JSON 均返回自己的编号和书名，而第三本仍为 404。
}
