package learn.c11.s05;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class 借阅服务 {
    private final 图书映射 bookMapper;

    public 借阅服务(图书映射 bookMapper) {
        this.bookMapper = bookMapper;
    }

    // 本节的错误用异常类型表达，HTTP 状态码由控制器决定。换成命令行调用也能复用相同规则。
    static class Missing extends RuntimeException {}
    static class Empty extends RuntimeException {}

    public 图书映射.Book find(int id) {
        var book = bookMapper.find(id);
        if (book == null) throw new Missing();
        return book;
    }

    // 03　控制器调用容器注入的服务代理。代理在进入方法前开始事务，下面两条写入共用它。
    // 用 new 手动创建服务绕过代理，注解就无法提供这里期待的事务边界。可对照 10.01。
    @Transactional
    public 图书映射.Book borrow(int id, String reader) {
        if (bookMapper.take(id) == 0) {
            // 更新没有命中。find 查不到就抛 Missing，查到说明没有可借副本。
            find(id);
            throw new Empty();
        }

        // 04　在这里打断点。第一次借阅成功后有 1 本。相同读者再借时，当前事务先把 1 改成 0。
        // 写入相同主键触发 DuplicateKeyException。让这个运行时异常传出，代理会回滚，库存恢复到 1。
        // 如果在这里吞掉异常并正常返回，代理可能提交第一次更新，造成无记录的库存损失。
        bookMapper.insert(id, reader.strip());

        // 05　正常路径在事务内读回当前值。代理在方法成功返回后提交，随后控制器才准备 201 响应。
        return find(id);
    }
}
