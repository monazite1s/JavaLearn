package learn.c05.s04;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

// 05.04 / 03　sh 脚本/运行.sh 05 04 03
// 页面需要“昵称 + 未读数”。先取用户编号才能查昵称，未读数可独立取得。
// 为了只研究依赖关系，手工完成阶段来模拟响应。这里一条线程就够了，没有发出网络请求。
// 三类连线分别为普通映射、依赖上一结果的异步查询、两份独立结果汇合。
public class 示例03_异步依赖与合并 {
    static CompletableFuture<String> page(
            CompletableFuture<Integer> id,
            Function<Integer, CompletableFuture<String>> lookup,
            CompletableFuture<Integer> unread) {
        // 输入是未来的 Integer。lookup 接收 Integer，却只交回一个“未来的 String”。
        // 用 thenCompose，等 lookup 交回的阶段也成功，name 才带着真正的 String 成功。
        CompletableFuture<String> name = id.thenCompose(lookup);

        // 普通转换用 thenApply。strip 直接返回 String，不会再发起一次异步操作。
        CompletableFuture<String> clean = name.thenApply(String::strip);

        // thenCombine 注册依赖，不负责启动这两份工作。若 unread 先到，就等 clean。
        // 只有两边都成功才调用这个函数。任一边失败不会触发这里的拼字符串操作。
        return clean.thenCombine(unread, (text, count) -> text + " · 未读 " + count);
    }

    public static void main(String[] args) throws Exception {
        var id = new CompletableFuture<Integer>();
        var nickname = new CompletableFuture<String>();
        var unread = new CompletableFuture<Integer>();
        var view = page(id, key -> {
            System.out.println("收到编号 " + key + "，现在才可以查昵称");
            return nickname;
        }, unread);

        // 反例用独立的映射观察类型。回调直接返回同一个手动阶段，无副作用，不会重复发请求。
        // thenApply 只关心“回调返回了吗”。一旦拿到内部阶段，外层工作就算完成。
        CompletableFuture<CompletableFuture<String>> nested = id.thenApply(key -> nickname);
        unread.complete(3);
        System.out.println("未读先到，页面完成 " + view.isDone());  // false
        // 编号到了，lookup 能交出 nickname 这个对象了，但它里面还没有昵称字符串。
        // 只返回对象的外层已完成，等待对象里面那个值的页面仍然没法拼接。
        id.complete(7);
        // 在下一行停下。顺序是 nested=true、nickname=false、view=false。
        // 这是两个独立信号。“拿到了未来值对象”与“这个对象已有实际结果”可以相隔很久。
        System.out.println("编号已到 nested=" + nested.isDone() + " nickname=" + nickname.isDone()
                + " view=" + view.isDone());
        nickname.complete("  小林  ");
        System.out.println(view.get(2, TimeUnit.SECONDS));          // 小林 · 未读 3
        // 试着把 page 的 thenCompose 改为 thenApply。左侧要求未来的 String，
        // 此时右侧却嵌套了两层，编译错误正好暴露了“还要等一次”的区别。
    }
}
