package learn.c13.s00;

import java.util.List;

// 13.00 / 04　sh 脚本/运行.sh 13 00 04
// 同一本书先后被 Ada、Lin、Ada 阅读。页面既要历史记录，又要独立读者数和热榜。
// 03 章讨论过哪些信息去重后再也找不回来。现在把这些选择放到真实 Redis 命令上。
// withRedis 启动专用本机实例并在最后清理。这里所有命令都只在这份练习数据上执行。
public class 示例04_阅读记录的五种结构 {
    record Result(String title, String language, List<String> history, long readers,
                  double views, List<String> ascending) {}

    static Result inspect() throws Exception {
        return 键的生命周期.withRedis(redis -> {
            // 01　String 适合整体读写。Hash 让多个命名字段共享同一键，读某字段不必取回整份 JSON。
            redis.set("book:42:title", "Java");
            redis.hset("book:42:meta", "language", "zh");
            redis.hset("book:42:meta", "edition", "2");

            redis.zadd("rank:views", 2, "book:7"); // 先放一个阅读量为 2 的参照
            for (String reader : List.of("Ada", "Lin", "Ada")) {
                // 02　同一次访问有三种不同的问题。三条命令依次执行，整体并没有事务保证。
                redis.rpush("book:42:history", reader); // 向右追加，重复的 Ada 也保留
                redis.sadd("book:42:readers", reader);  // 每个不同的读者只算一次
                redis.zincrby("rank:views", 1, "book:42"); // 书号是成员，累计访问次数是分数
            }
            // 03　LRANGE 和 ZRANGE 的结束下标包含在范围内，-1 指末项。
            // ZRANGE 默认从低分到高分，本例 7 号书在 42 号书之前。Java subList 则不含结束位置。
            // 最终 history=[Ada, Lin, Ada]，readers=2，views=3.0。
            // book:7 的分数是 2，因此升序排名 [book:7, book:42]。
            return new Result(redis.get("book:42:title"), redis.hget("book:42:meta", "language"),
                    redis.lrange("book:42:history", 0, -1), redis.scard("book:42:readers"),
                    redis.zscore("rank:views", "book:42"), redis.zrange("rank:views", 0, -1));
        });
    }

    public static void main(String[] args) throws Exception {
        System.out.println(inspect());
        // 阅读量 3，独立读者 2。若只保存 Set，无法从结果恢复 Ada 第二次访问发生在何时。
        // 实际还要限制历史长度，并核算键的内存成本。为了演示才在一次请求中逐条发送这些命令。
    }
}
