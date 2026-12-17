# 03.06　哈希表与有序树

[本章导航](../README.md) · [课程目录](../../README.md)

## 先在纸上走一次查找

前置为 02 的类与相等性、03.03 的 Map。已安装 19，清单只列 8、11、17、21。查 `get(19)` 的答案是空，查能用的最高版本却应返回 17。为了解释差异，先看存入时做了什么。

### 哈希表如何缩小范围

先把键转换成整数哈希，再把它映射到有限个桶。桶比潜在键少，两个键可能去同一个桶。只有进一步检查键的相等性才能决定新增还是替换。下表故意让三个对象的哈希都是 7，桶编号由表的实现决定。

| 写入 | 同一候选区已有的 id | 是否有相等键 | 写入后大小 |
| --- | --- | --- | --- |
| Key(1) → 初稿 | 无 | 否 | 1 |
| Key(2) → 另一个文件 | 1 | 否 | 2 |
| 新建 Key(1) → 修订 | 1、2 | 是 | 2 |

分布良好时 get 和 put 通常接近 O(1)。大量碰撞会增加检查量，扩容也有代价。默认的 HashSet 可以理解成只关心键的存在性。若只想保留首次插入顺序，LinkedHashMap 会额外维护顺序。顺序和大小关系是两件事。

### 树如何排除一批候选项

下面是一棵可能的二叉搜索树。左子树里的键都比当前键小，右子树都更大。查 19 时先排除 8，再排除 21 以及它右侧的一切。右下方再没有更好的候选，保留 17。若每次都把更大的键挂到最右边，一棵普通搜索树会长成链。TreeMap 用红黑树维持平衡，使 get、put、remove 在 O(log n) 内完成。

```text
         11          19 > 11，记住 11，向右
        /  \
       8    21       19 < 21，向左
           /
          17         19 > 17，改记 17，再向右为空
```

想象 1024 个候选，每次约减半，约 10 次就缩到 1 个。这解释了对数量级的增长速度，具体比较次数取决于树形。比较器返回零会让 TreeMap 视为同一键，TreeSet 判重也遵循这个规则。尽量让比较器的零值与 equals 一致。

## 源码与运行

- [键的身份.java](src/main/java/learn/c03/s06/键的身份.java)
- [示例01_碰撞与覆盖.java](src/main/java/learn/c03/s06/示例01_碰撞与覆盖.java)
- [示例02_范围与比较规则.java](src/main/java/learn/c03/s06/示例02_范围与比较规则.java)
- [键的身份测试.java](src/test/java/learn/c03/s06/键的身份测试.java)

从根目录执行 `sh 脚本/运行.sh 03 06`。观察精确查询得到 null，向下查得 17。哈希碰撞后仍有两项，覆盖返回初稿。范围查询先打印 `[11, 17]`，通过视图删除 11 后原树只剩 `[8, 17, 21]`。按长度比较只剩一个名字，加入第二条比较规则后有两个。

## 练习与核对

1. 查询 7 和 17。floorKey(7) 没有下界候选，返回 null。floorKey(17) 命中自身，lowerKey(17) 只能取 11。
2. 要求改范围内的键时不影响原树。改成 `new TreeMap<>(range)` 再删除，原树中 11 应仍存在。这里只复制映射结构，可变值仍可能由两张表共享。
3. 故意把 id 改成可变对象的字段。先推演键的哈希会怎样变，再说明为什么不能依赖这种用法的查询结果。修复时可以改用不可变的编号作键。

[Java 17 Object](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html) · [HashMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html) · [TreeMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/TreeMap.html) · [Map 的可变键约定](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Map.html)
