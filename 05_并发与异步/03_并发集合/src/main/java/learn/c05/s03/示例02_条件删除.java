package learn.c05.s03;

import java.util.*;
import java.util.concurrent.*;

// 05.03 / 02　根目录执行 sh 脚本/运行.sh 05 03 02。
// 对照主例 并发计数.java，这次只看“条件删除”。
/** 旧请求能否删除已经更新的条目？ */
public class 示例02_条件删除 {
    public static void main(String[] args) throws Exception {
        // remove 方法比较预期值与当前值，匹配则删除返回 true，不匹配保留原值返回 false。
        var versions = new ConcurrentHashMap<String,Integer>();
        versions.put("tea", 1);
        int before = versions.get("tea");
        // 模拟另一个请求趁你做别的事时，已经把 1 改成了 2。旧请求仍拿着 before=1。
        // 若无条件 remove("tea") 会误删别人的新结果，先单独 get 再 remove
        // 中间仍可能被插入写操作。
        versions.replace("tea", 1, 2);
        // 删除也带上预期值，防止误删后来写入的版本。
        System.out.println("旧版本删除 " + versions.remove("tea", before));
        System.out.println("仍在的版本 " + versions.get("tea"));
        System.out.println("新版本删除 " + versions.remove("tea", 2));
    }
}
