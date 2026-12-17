package learn.c12.s00;


// 12.00 / 01　根目录执行 sh 脚本/运行.sh 12 00 01。
// 对照主例 边界断言.java，这次只看“商和余数”。
public class 示例01_商和余数 {
    public static void main(String[] args) throws Exception {
        // 18、19、20 条都应落在两页，21、22 条才进入三页。
        // 把错误公式写成整商固定加 1，只有 20 在这五个样本中暴露问题。测试要覆盖规则发生切换的点。

        // 整数相除舍弃小数部分。18 除以 10 商 1 余 8，所以需要两页。
        // 20 的余数是零，不应再为它额外加一页。
        // 在满页的两侧取样，找出整数除法何时少算一页。
        int size = 10;
        for (int count = 18; count <= 22; count++) {
            int quotient = count / size;
            int remainder = count % size;
            System.out.printf("条数=%d，整页=%d，剩余=%d，实际需要=%d%n",
                count, quotient, remainder, 边界断言.pages(count, size));
        }
    }
}
