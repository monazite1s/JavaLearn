package learn.c13.s01;

import java.time.Duration;
import learn.common.临时缓存服务;
import org.springframework.cache.annotation.*;
import org.springframework.context.annotation.*;
import org.springframework.data.redis.cache.*;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;

// 13.01　相同参数调用两次，怎样知道第二次有没有执行方法体？
// 在项目根目录运行 sh 脚本/运行.sh 13 01。对应断言在 缓存命中测试.java。

// 调用了两次 title，为什么方法体只执行一次？
// 把 @Cacheable 看成代理包围的一块判断逻辑。进入代理时先根据缓存名称和参数生成键。
// 这里只有一个 int 编号，重复传 42 会查同一个缓存项。
// 找到值就直接返回，未命中才进入 title，拿到结果后再写回。
// 缓存存的是上一次计算的结果，不会在命中时重新执行方法。

@Configuration(proxyBeanMethods = false)
@EnableCaching
public class 缓存命中 {
    // @EnableCaching 启用基于代理的缓存处理。调用方从容器获得 Catalog 代理。
    // 代理先检查 books 缓存。命中时直接返回保存的字符串，未命中才运行方法并存入结果。
    // 本例单个整数参数作为键。RedisCacheManager 设定 60 秒有效期，采用字符串序列化。
    // 计数器仅用于串行演示。
    public static class Catalog {
        private int reads;

        // 这里每次真正读取都把 reads 加一，并把次数拼进返回字符串。
        // 42@1 再次出现能说明复用了早先结果。换成 7，键不同会重新计算。
        // 只驱逐 42 时，下一次查 42 要重建，7 仍应保留。
        // 计数器只为顺序实验展示，不能直接拿去做多线程统计。
        @Cacheable("books")
        public String title(int id) {
            return id + "@" + (++reads);
        }

        // 内部 this.title 绕开代理，可能在缓存仍有值时继续执行方法体。
        // 反过来，方法确实被调用过却没命中，先检查拿到的是代理还是手工实例、键是否一致、写是否已经完成以及
        // TTL。这里明确使用立即写入，以观察驱逐后紧接着的读取。
        public String internalRead(int id) {
            // 直接进入当前实例的方法体，没有再次穿过 Spring 代理。
            return this.title(id);
        }

        @CacheEvict("books")
        public void invalidate(int id) {
            // 缓存删除由 Spring 代理在方法成功返回后执行。
        }
    }

    // 仅在类上写注解无法让任意对象自动缓存。检查对象从哪里获得、调用是否经过代理，以及缓存名称与键是否一致。
    // 断点停留超过 60 秒也可能使缓存自然过期。关闭时先销毁应用上下文和连接工厂，再退出临时 Redis。
    @Bean
    Catalog catalog() {
        return new Catalog();
    }

    @Bean
    LettuceConnectionFactory factory(临时缓存服务 lab) {
        var config = new RedisStandaloneConfiguration(临时缓存服务.HOST, lab.port());
        config.setPassword(lab.password());
        return new LettuceConnectionFactory(config);
    }

    @Bean
    RedisCacheManager cacheManager(LettuceConnectionFactory factory) {
        var defaults = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(60))
                .serializeValuesWith(SerializationPair.fromSerializer(new StringRedisSerializer()));
        // 本节必须在下一行看到上一步的写入或失效。Spring Data Redis 4.0.9 使用支持异步的
        // 驱动时，默认写入器可能在实际删除完成前就返回，紧接着查 1 就仍可能得到 1@1。
        // 这里明确选择同步写入。代价是调用线程需要等待命令完成。它不提供跨请求的原子性。
        var writer = RedisCacheWriter.create(factory, config -> config.immediateWrites());
        return RedisCacheManager.builder(writer).cacheDefaults(defaults).build();
    }

    record Reads(String first, String second, String afterEviction) {}

    static <T> T withCatalog(java.util.function.Function<Catalog, T> experiment) throws Exception {
        try (var lab = new 临时缓存服务();
             var context = new AnnotationConfigApplicationContext()) {
            context.getBeanFactory().registerSingleton("redisLab", lab);
            context.register(缓存命中.class);
            context.refresh();
            return experiment.apply(context.getBean(Catalog.class));
        }
    }

    static String selfCalls(int id) throws Exception {
        return withCatalog(books -> {
            String first = books.title(id);
            String internal = books.internalRead(id);
            String last = books.title(id);
            return "代理=" + first + " 内部=" + internal + " 再经代理=" + last;
        });
    }

    static Reads run(int firstId, int secondId) throws Exception {
        return withCatalog(books -> {
            String first = books.title(firstId);
            String second = books.title(secondId);
            books.invalidate(firstId);
            return new Reads(first, second, books.title(firstId));
        });
    }

    public static void main(String[] args) throws Exception {
        示例01_相同参数与不同参数.main(args);
        示例02_按键失效.main(args);
        示例03_内部调用与代理.main(args);
    }

    // 自测　将第二次查询换成 8，再重复查询 8。第二次读取 8 应复用首次查询的后缀。
    // 把断点放在方法体内核对进入次数。
}
