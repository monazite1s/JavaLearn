package learn.c01.s01;

/** 满减与会员条件如何组合？ */
public class 示例02_关系与逻辑运算 {
    public static void main(String[] args) {
        // cents 恰好等于门槛，所以 >= 返回 true。
        // 会员条件仍然是 false，必须同时满足的条件最终为 false，邮费仍是 600。
        // 把 >= 误写成 > 时，仅核对最终邮费可能发现不了这个错误。

        // 把非会员且刚达门槛这一项代入真值表。它能区分必须同时满足和只需满足一条这两种业务要求。

        int cents = 10_000;
        boolean member = false;
        boolean qualified = cents >= 10_000;
        System.out.println("达标 " + qualified);
        System.out.println("同时满足 " + (member && qualified));
        System.out.println("任选其一 " + (member || qualified));
        System.out.println("需要付邮费 " + !(member && qualified));
        System.out.println("最终邮费 " + (member && qualified ? 0 : 600));
    }
}
