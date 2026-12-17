# 11.04　用 fetch 联调一次真实报价

[上一节](../03_参数校验与异常处理/README.md) · [本章](../README.md) · [总目录](../../README.md)

本节把一个商品详情页的“计算总价”按钮接到后端。报价指服务端返回的本次价格试算。先带着一件事读代码。**用户在页面把单价改成 1 分，后端凭什么仍能保证正确报价？** 请求只接受编码和数量，服务从自己的只读价格表取价。本节运行真实 HTTP 服务，数据只在内存里。报价成功不会创建订单、锁价或扣库存。

```sh
sh 脚本/运行.sh 11 04
```

默认随机分配本机端口，发出三次 POST /quotes 后自动关闭。看 Maven 输出末尾的三行。

```text
200 {"sku":"TEA","quantity":2,"unitPriceCents":1990,"totalCents":3980}
400 {"code":"INVALID_REQUEST"}
404 {"code":"SKU_NOT_FOUND"}
```

## 一份 JSON 能解析，为什么还可能被拒绝？

这一节用一份小请求划清传输和业务的边界。sku 表示商品代码，quantity 表示请求数量。TypeScript 的静态声明不能保证网络上发送的字段类型。后端先决定允许哪些 JSON 形状，再检查字段值是否有效，最后查询代码是否存在。

看 strictInput 的配置。发现同一个 JSON 对象里出现重复键时拒绝读取。目标为字符串时不接受把数字等值静默转换成文本。数量的类型规则还要对照请求类和本模块的其他 Jackson 设置，不能把针对 String 的规则想成所有字段都一样。

请求记录类把缺失与零分开，允许的数量是 1 到 99。无法构造请求时走读取错误分支。若请求已经有效但代码查不到，业务才返回 SKU_NOT_FOUND。即便两种情况都没有金额，前端给用户的下一步提示也应不同。

## 源码阅读顺序

1. [报价接口.java](src/main/java/learn/c11/s04/报价接口.java) 的 @PostMapping 将方法和路径对应起来。断点放在 create 的第一条语句。
2. [报价请求.java](src/main/java/learn/c11/s04/报价请求.java) 在进入 create **之前**构造。数字 0 在构造器里被拒绝，字符串 "2" 在绑定阶段就被拒绝。可分别在构造器和 invalidBody 里停住检查。
3. [报价服务.java](src/main/java/learn/c11/s04/报价服务.java) 在价格表里找商品。UNKNOWN 能走进服务但没有价格，返回空 Optional。接口把空结果翻译成 404。已知商品得到带单价和总价的响应对象。
4. 最后再读 [报价应用.java](src/main/java/learn/c11/s04/报价应用.java) 和 [配置](src/main/resources/application.properties)。这是本节主动选择的严格契约。Jackson 的字符串转换和重复键处理也需要单独设置。可回看 10.00 的构造器注入与 11.00 的启动流程。

## 用前端代码改一次输入

在第一个终端执行以下命令，只给这一次运行设置端口。看到“接收 POST”后保持运行。

```sh
QUOTE_PORT=18080 sh 脚本/运行.sh 11 04
```

在另一个终端运行以下命令。使用支持 fetch 的 Node 可避免浏览器跨域限制。本节没有开放跨域。

```sh
node --input-type=module <<'JS'
const request = { sku: "MILK", quantity: 3 }
const response = await fetch("http://127.0.0.1:18080/quotes", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(request)
})
const data = await response.json()
console.log(response.status, response.ok ? data.totalCents : data.code)
JS
```

先看到 `200 1950`。依次尝试把数量改成字符串、增加 unitPriceCents 字段、把编码改成小写。每次只改一处。前两个请求应得到 `400 INVALID_REQUEST`，第三个得到 `404 SKU_NOT_FOUND`。fetch 收到 400 时仍然会返回 Response，不能只写 catch。结束时在第一个终端按 Ctrl+C。

**练习**　先给 [报价接口测试.java](src/test/java/learn/c11/s04/报价接口测试.java) 加一个未知商品 COFFEE 的 404 断言。随后让商品上架，每件 1250 分。将原断言换成购买两件得 2500 分，保留另一个未知商品用例。想一想如果价格在用户下单前发生变化，应该在哪里复核。

参考 [Spring REST 指南](https://spring.io/guides/gs/rest-service) · [Spring MVC 请求体绑定](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestbody.html)

## 选读

需要单独调试输入时可看[命令行输入](命令行输入.md)和[请求对象](请求对象.md)。两个小例子在独立子包里，不参与接口实现。
