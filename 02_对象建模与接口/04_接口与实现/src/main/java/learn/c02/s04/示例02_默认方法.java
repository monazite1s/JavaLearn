package learn.c02.s04;
import static learn.c02.s04.配送接口.*;

// 02.04 / 02　根目录执行 sh 脚本/运行.sh 02 04 02。
// 本节的共用定义在 配送接口.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_默认方法 {
    public static void main(String[] args) {
        // 先进入接口的 description，再跟入 name 或 fee。
        // 共用方法体能调回不同实现，关键在于 this 仍然是具体的配送对象。

        // 当数组循环到加急时，this 就是那一个 Express 实例。
        // 调用 name 得到“加急”，把 this 传给 quote 后又会调用它的 fee。
        // 附加费保存在具体对象里，所以还可以再创建一份附加费不同的加急服务。
        Shipping standard = new ByWeight();
        Shipping pickup = new Pickup();
        // 02 默认方法把共同的显示逻辑留在接口中。
        Shipping[] choices = {standard, pickup, new Express(5)};
        for (Shipping service : choices) {
            System.out.println("02 " + service.description(2));
        }
    }
}
