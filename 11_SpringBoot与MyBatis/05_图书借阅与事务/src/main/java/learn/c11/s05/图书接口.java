package learn.c11.s05;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/books")
public class 图书接口 {
    private final 借阅服务 service;

    public 图书接口(借阅服务 service) {
        this.service = service;
    }

    // 请求只允许传读者名。书号来自路径，余量来自数据库。
    // 不要把演示中的可填姓名当成登录身份。上线服务应从认证上下文读取当前用户。
    record Form(@NotBlank @Size(max = 32) String reader) {}

    @GetMapping("/{id}")
    public 图书映射.Book get(@PathVariable("id") int id) {
        return service.find(id);
    }

    // 02　POST /books/1/loans 先把路径变量转成 int，用 @RequestBody 将 JSON 读成 Form。
    // @Valid 触发字段校验。空姓名得到 400，断点不会进入 borrow。直接 new Form 不会启动 MVC 校验。
    @PostMapping("/{id}/loans")
    @ResponseStatus(HttpStatus.CREATED)
    public 图书映射.Book borrow(@PathVariable("id") int id, @Valid @RequestBody Form form) {
        return service.borrow(id, form.reader());
    }

    // 06　异常走到这里时，服务的事务代理已经处理完回滚。前端应根据稳定的 code 分支。
    // 这条写入只有借阅复合主键可能重复。若再加其他唯一约束，需要区分冲突来源。
    @ExceptionHandler(DuplicateKeyException.class)
    ResponseEntity<Map<String, String>> duplicate() {
        return error(HttpStatus.CONFLICT, "ALREADY_BORROWED");
    }

    @ExceptionHandler(借阅服务.Empty.class)
    ResponseEntity<Map<String, String>> soldOut() {
        return error(HttpStatus.CONFLICT, "NO_COPIES");
    }

    @ExceptionHandler(借阅服务.Missing.class)
    ResponseEntity<Map<String, String>> missing() {
        return error(HttpStatus.NOT_FOUND, "BOOK_NOT_FOUND");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    ResponseEntity<Map<String, String>> invalid() {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
    }

    private static ResponseEntity<Map<String, String>> error(HttpStatus status, String code) {
        return ResponseEntity.status(status).body(Map.of("code", code));
    }
}
