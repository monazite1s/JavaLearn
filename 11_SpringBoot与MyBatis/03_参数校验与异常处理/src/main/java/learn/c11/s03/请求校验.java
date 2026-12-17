package learn.c11.s03;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.context.ConfigurableApplicationContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.MethodArgumentNotValidException;

// 11.03　直接调用 submit 能传入空字符串，为什么同样的数据经 HTTP 却得到 400？
// 在项目根目录运行 sh 脚本/运行.sh 11 03。对应断言在 请求校验测试.java。

// 为什么直接调用可以经过，发 HTTP 却会被挡住？
// @RequestBody 让 MVC 从请求体读取数据并尝试构造 Form。
// 只有能解析成目标类型，后续才有对象可以验证。JSON 结构损坏时，先出错的是消息读取。
// JSON 合法而 name 是三个空格时，字符串能正常创建，随后才轮到 @NotBlank。
//
// 自己创建控制器直接调用 submit，普通 Java 调用不会自动重演 HTTP 参数解析和校验。
// 想检查约束定义就单独用 Validator，想检查客户端看到的错误正文就走一次真实 HTTP。
// 两个测试覆盖的边界不同。

@SpringBootApplication
@RestController
public class 请求校验 {
    // 第二道检查由 @Valid 触发。@NotBlank 同时排除 null、空字符串和纯空白。
    // 字段通过后才调用 submit 拼接问候。直接用 new 创建 Form，
    // 或在 Java 中直接调用普通方法，都不会凭空触发这一整套 MVC 校验流程。
    // 第二个编号实验会把同一份空白姓名分别送进这两条路径。
    record Form(@NotBlank String name) {}

    // 第一道检查发生在读取 @RequestBody 时。框架尝试把 JSON 转成 Form 记录。
    // 只发送一个左花括号，连完整对象都读不出来，后面的字段约束没有机会执行。
    // 发送一对完整花括号则语法正确，姓名字段在当前配置下得到 null。
    // 先把 JSON 转为 Form，再按字段约束校验，成功后才调用 submit。
    @PostMapping("/names")
    public String submit(@Valid @RequestBody Form form) {
        return "Hello " + form.name();
    }

    // @Valid 提示框架执行校验。@NotBlank 要求非 null 并至少包含一个非空白字符。
    // 约束失败时，MVC 沿异常处理路径走，当前示例用
    // MethodArgumentNotValidException 返回 400 和 name
    // required。不能据此推断所有 400 都经过这个处理器。
    // invalid 使用 @ExceptionHandler 指定它负责处理的异常类型。
    // 字段不符合要求时，方法参数校验失败，处理器构造固定文本 name required。
    // 读取失败走的是另一种异常，因此使用框架提供的错误响应。
    // 若把所有异常都捕获后统一返回姓名为空，调用方可能反复填写一个原本有效的姓名，真正的格式问题却始终没解决。
    // 只处理字段校验异常，JSON 语法错误走框架的解析错误分支。
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> invalid() {
        return ResponseEntity.badRequest().body("name required");
    }

    static ConfigurableApplicationContext start() {
        // 每次选择空闲端口，关闭上下文时一并关闭服务器。
        return SpringApplication.run(请求校验.class, "--server.address=127.0.0.1", "--server.port=0");
    }

    static int port(ConfigurableApplicationContext context) {
        return context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
    }

    static HttpResponse<String> post(int port, String json) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/names"))
            .timeout(Duration.ofSeconds(5)).header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    public static void main(String[] args) throws Exception {
        try (var context = start()) {
            int port = port(context);
            String[] bodies = {"{\"name\":\"Ada\"}", "{}", "{\"name\":\" \"}", "{"};
            for (String json : bodies) {
                var response = post(port, json);
                System.out.printf("实验 POST [%s] → %d [%s]%n", json, response.statusCode(), response.body());
            }
        }
    }

    // 自测　增加两端有空格的有效姓名，先观察保留空格的结果，再在 submit 里用 strip 清理。
    // 应返回 Hello Ada，纯空格仍为 400。
}
