package learn.c13.s02;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;

// 13.02　缓存穿透、热点键击穿和集中失效分别怎样改变回源请求数？
// 在项目根目录运行 sh 脚本/运行.sh 13 02。对应断言在 缓存故障测试.java。

// 为什么缓存里还需要保存“没找到”？
// 先把对象不存在和缓存没有记录分开。map 查不到 Entry 意味着尚未加载或已失效。
// Entry 里有 Optional.empty 则表示最近查过，确实没有这份数据。
// 为这个否定结果设短期有效时间，能挡住反复查询同一个无效编号的请求。
// 此时若新建了对象，也要主动失效或等待短期到期。
//
// 雪崩关注大量不同键同时失效等造成的集中回源。有效期增加按键分散的偏移能摊开一批重建。
// 偏移分布仍与键有关，整套 Redis 不可用也不能靠错开 TTL 解决。
// 示例只在一个进程内协调，真实多实例还需限制回源并发并考虑加载超时。

// 缓存穿透指反复查询不存在的数据，缓存里始终没有正常值。缓存击穿关注单个热点键失效瞬间出现的大量回源。
// 缓存雪崩关注许多键集中失效，或缓存整体不可用时后端承受的压力。
// 先辨别有多少个键、请求是否同时发生、数据源是否有值，才能决定如何处理。
public class 缓存故障 {
    record Entry(Optional<String> value, long expiresAt) {}

    // Entry 把结果和失效秒数放在一起。
    // Optional.empty 表示已确认查无此项，和 Map 中没有记录是两件事。
    // 判断使用 now < expiresAt，刚好到期就会重新加载。
    // 这里没有后台清扫任务，只有下一次访问才会检查期限。
    private final ConcurrentHashMap<Integer, Entry> entries = new ConcurrentHashMap<>();

    void invalidate(int id) {
        entries.remove(id);
    }

    // 不要把 compute 的进程内原子更新理解成跨实例互斥。
    // 耗时网络请求放在计算函数里可能拖慢同一桶上的操作。此模型也没有容量淘汰或故障切换。
    // 模拟大量随机不存在的键时，短 TTL 本身并不会立即释放内存。
    // now 为调用方传入的逻辑秒数，便于精确复现到期边界。
    Optional<String> get(int id, long now, IntFunction<String> load) {
        // 穿透针对原数据缺失。击穿针对本来有数据、却突然过期的热门键。
        // 这里用 compute 合并同键更新，第一人加载完，后面的人检查到有效结果就复用。
        // 2 号键在时刻 0 写入，TTL=62，时刻 61 仍命中，62 已不满足严格小于条件。
        return entries.compute(id, (key, old) -> {
            if (old != null && now < old.expiresAt()) return old;
            var result = Optional.ofNullable(load.apply(key));
            // 用键决定偏移量，方便复现实验。空值只保留 5 秒。
            int ttl = result.isEmpty() ? 5 : 60 + Math.floorMod(key, 11);
            return new Entry(result, now + ttl);
        }).value();
    }

    public static void main(String[] args) throws Exception {
        示例01_短暂缓存空值.main(args);
        示例02_热点请求合并.main(args);
        示例03_过期时间错峰.main(args);
    }

    // 自测　在第 1 秒创建数据后先 invalidate(7)。
    // 确认第 1 秒就读到 Java，累计查询两次，第 5 秒仍命中。
}
