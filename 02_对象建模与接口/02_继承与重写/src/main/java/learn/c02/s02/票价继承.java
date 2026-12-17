package learn.c02.s02;

// 02.02　子类有构造器，为什么创建学生票还会触发父类的价格校验？
// 在项目根目录运行 sh 脚本/运行.sh 02 02。对应断言在 票价继承测试.java。

// 沿着构造链走一次，再沿调用链返回
// StudentTicket 是特殊的 Ticket。
// 调用子类构造器时，super(show, listed) 明确把两个参数交给父类初始化。
// 当原价为负，父类直接抛错，调用端不会得到半个可用的学生票。构造器不会像普通方法那样被继承。

// StudentTicket extends Ticket 表达学生票也能当作一张票使用。
// 父类管理票的基础信息，并提供 price 与 description。
// 子类继承可以访问的行为，通过重写 price 改变价格计算。
// 父类的私有字段仍然是对象状态的一部分，子类不能像使用自己的字段那样直接访问它们。
public class 票价继承 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_父类构造方法.main(args);
        示例02_重写与原价.main(args);
        示例03_构造参数校验.main(args);
    }

    // 构造方法不会被继承。
    // 创建学生票时，先通过 super(show, listed) 让父类完成校验和赋值，再继续子类构造方法。
    // 这里的 super(...) 是构造调用。
    // 后面的 super.price() 是在当前对象上选择父类中的方法实现，两者用途不同。
    static class Ticket {
        private final String show;
        private final int listed;

        Ticket() {
            this("日场", 20);
        }

        Ticket(String show, int listed) {
            if (listed < 0) throw new IllegalArgumentException("原价不能为负");
            this.show = show;
            this.listed = listed;
        }

        int price() {
            return listed;
        }

        String description() {
            // 这里的 price() 会根据当前对象选择实现。
            return show + " " + price() + "元";
        }
    }

    // 负数原价通过子类传给父类，父类抛出异常，控制流跳到 catch。此时没有学生票被交付。
    // 无需在两个构造方法重复同一份校验。
    static class StudentTicket extends Ticket {
        StudentTicket() {
            this("日场", 20);
        }

        StudentTicket(String show, int listed) {
            // 本例 Ticket 恰好有无参构造器。若删掉显式 super 调用，Java 17 会隐式尝试
            // super()，夜场 21 便可能悄悄变成日场 20。若父类无可访问的无参构造器，编译就会失败。
            // 这是两种不同的排错路径。
            super(show, listed); // 父类维护自己的私有字段
        }

        @Override
        int price() {
            // 父类的 description 调用 price 时，接收者仍是这张学生票，所以进入重写的方法。
            // 里面用 super.price() 取得原价 21，再做整数除法得到 10。
            // 若误写成 price() / 2，就会不断调回自己。
            // @Override 能让编译器发现把方法签名写错的情况。
            return super.price() / 2;
        }

        int listPrice() {
            return super.price();
        }

        int saving() {
            return listPrice() - price();
        }
    }

    // 自测　继承 Ticket，实付为原价的三分之一，向下取整。
    // 使用 20 元和 21 元分别验证 6 元与 7 元，复用父类描述。
}
