package learn.c11.s04;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// 01. 根目录运行 sh 脚本/运行.sh 11 04。按 POST /quotes → 绑定请求 → create → quote → HTTP 响应阅读。
//     @RestController 让返回内容写进响应体。本例由 Spring MVC 选择 JSON 转换器序列化响应对象。
@RestController
public class 报价接口 {
    private final 报价服务 service;

    // 02. 可以把它想成接收 service 参数的路由工厂。Spring 在启动时找到报价服务实例，调用这个构造器传入依赖。
    //     服务只负责查价。把 HTTP 状态码留在此处，日后换成批处理入口也能复用报价规则。
    public 报价接口(报价服务 service) {
        this.service = service;
    }

    // 03. 客户端提交的 JSON 先由 Jackson 转成报价请求。构造成功后 Spring 才调用 create。
    //     把断点分别放在 create 和 invalidBody 方法体内。quantity 为 0 时只会进入后者。
    @PostMapping("/quotes")
    public ResponseEntity<?> create(@RequestBody 报价请求 request) {
        // 04. ResponseEntity 同时描述状态、响应头和正文。<?> 表示这里未限定一种正文类型，和 TS 的可选属性无关。
        //     成功正文有 totalCents，失败正文有 code。客户端先按响应状态选择处理分支。
        var result = service.quote(request);
        // 05. UNKNOWN 是格式合法的编码，直到查价才知道商品不存在，因此返回 404。
        //     先排除空结果再调用 get()。直接从空 Optional 取值会抛 NoSuchElementException。
        if (result.isEmpty()) {
            return ResponseEntity.status(404).body(new 错误("SKU_NOT_FOUND"));
        }
        return ResponseEntity.ok(result.get());
    }

    // 06. 本处理器只处理无法读取的请求体。语法错误、类型转换失败和构造时拒绝的数量都返回同一错误码。
    //     例如媒体类型不支持时可能返回 415，不能假设所有 4xx 都有以下 JSON 结构。
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<错误> invalidBody() {
        return ResponseEntity.badRequest().body(new 错误("INVALID_REQUEST"));
    }

    record 错误(String code) {}
}
