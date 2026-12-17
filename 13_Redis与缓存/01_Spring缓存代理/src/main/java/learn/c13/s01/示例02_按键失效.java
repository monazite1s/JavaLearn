package learn.c13.s01;

import static learn.c13.s01.缓存命中.*;

// 13.01 / 02　根目录执行 sh 脚本/运行.sh 13 01 02。
// 本节的共用定义在 缓存命中.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_按键失效 {
    public static void main(String[] args) throws Exception {
        // 先预热两个编号。若只测同一个键，即便错误地清空了整个缓存，下一次重新加载仍然符合表面预期。

        // 先把 1 和 2 加入缓存。
        // invalidate 的方法体为空，代理会在方法成功返回后处理 @CacheEvict。
        // 编号 2 继续得到原值，1 的下一次读取才使计数变成 3。把断点打在 ++reads，命中时不会停下来。
        withCatalog(books -> {
            System.out.println("02 预热 " + books.title(1) + " / " + books.title(2));
            books.invalidate(1);
            // 先读取没有失效的编号，再观察另一个编号是否回源。
            System.out.println("02 保留 " + books.title(2));
            System.out.println("02 重建 " + books.title(1));
            System.out.println("02 再读 " + books.title(1));
            return null;
        });
    }
}
