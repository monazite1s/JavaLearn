package learn.c02.s02;
import static learn.c02.s02.票价继承.*;

// 02.02 / 01　根目录执行 sh 脚本/运行.sh 02 02 01。
// 本节的共用定义在 票价继承.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_父类构造方法 {
    public static void main(String[] args) {
        // 在 StudentTicket 构造方法处进入父类，跟踪 21 存入 listed 的过程。
        // 再打开 description，注意它只写了一份。
        // 对普通票调用时读到 21，对学生票调用时进入子类 price 得到 10。父类方法也能调用重写后的行为。
        // 01 普通票和学生票共用场次信息。
        Ticket normal = new Ticket("夜场", 21);
        StudentTicket student = new StudentTicket("夜场", 21);
        System.out.println("01 普通 " + normal.description());
        System.out.println("01 学生 " + student.description());
    }
}
