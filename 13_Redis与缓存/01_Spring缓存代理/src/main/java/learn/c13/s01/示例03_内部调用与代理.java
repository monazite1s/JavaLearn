package learn.c13.s01;

import static learn.c13.s01.缓存命中.*;

// 13.01 / 03　根目录执行 sh 脚本/运行.sh 13 01 03。
// 本节的共用定义在 缓存命中.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_内部调用与代理 {
    public static void main(String[] args) throws Exception {
        // selfCalls 先通过代理填充缓存，再调用 internalRead。
        // 后者在目标对象内部调用 this.title，跳过代理，因而真实次数增加，原缓存条目没有更新。
        // 最后再次通过代理仍取回第一份结果。直接 new Catalog 则从一开始就没有代理。
        // 比较外部代理调用和 this.title 对缓存的影响。
        System.out.println("03 " + selfCalls(42));
        Catalog raw = new Catalog();
        System.out.println("03 手动创建 " + raw.title(42) + " / " + raw.title(42));
    }
}
