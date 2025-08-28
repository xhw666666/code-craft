# 函数式编程学习测试类

本项目包含了三个专门用于学习函数式接口和Lambda表达式的测试类，涵盖了从基础到高级的各个方面。

## 测试类说明

### 1. FunctionalInterfaceTest.java
**基础函数式接口和Lambda表达式学习**

包含以下学习内容：
- 基本函数式接口（Function、Predicate、Consumer、Supplier）
- 自定义函数式接口
- Lambda表达式在集合操作中的应用
- 高阶函数
- Optional与Lambda表达式的结合
- Lambda表达式在异常处理中的应用
- Lambda表达式在比较器中的应用
- Lambda表达式在事件处理中的应用
- Lambda表达式的闭包特性

### 2. AdvancedFunctionalProgrammingTest.java
**高级函数式编程概念学习**

包含以下学习内容：
- 柯里化(Currying)和部分应用
- 函数组合(Composition)
- 惰性求值(Lazy Evaluation)
- 模式匹配(Pattern Matching)
- Monad模式
- 记忆化(Memoization)
- 管道模式(Pipeline Pattern)
- 函数式错误处理(Either模式)

### 3. StreamApiLearningTest.java
**Stream API深入学习**

包含以下学习内容：
- Stream基本操作（filter、map、sorted等）
- Stream终端操作（forEach、count、anyMatch等）
- Stream归约操作（reduce、collect）
- Stream收集器（Collectors）
- Stream并行处理
- Stream中间操作（distinct、peek、flatMap等）
- 数值流（IntStream、LongStream、DoubleStream）
- 无限流
- 复杂Stream操作

## 运行测试

你可以单独运行每个测试方法来学习特定的概念：

```bash
# 运行基础函数式接口测试
mvn test -Dtest=FunctionalInterfaceTest#testBasicFunctionalInterfaces

# 运行高级函数式编程测试
mvn test -Dtest=AdvancedFunctionalProgrammingTest#testCurrying

# 运行Stream API测试
mvn test -Dtest=StreamApiLearningTest#testBasicStreamOperations
```

## 学习建议

1. **循序渐进**：从`FunctionalInterfaceTest`开始，理解基础概念
2. **实践为主**：运行测试并观察输出结果，理解每个概念的实际效果
3. **修改实验**：尝试修改Lambda表达式和函数，观察不同的结果
4. **结合实际**：思考这些概念在实际项目中的应用场景

## 核心概念速查

### 基本函数式接口
- `Function<T, R>`: 接收T类型参数，返回R类型结果
- `Predicate<T>`: 接收T类型参数，返回boolean
- `Consumer<T>`: 接收T类型参数，无返回值
- `Supplier<T>`: 无参数，返回T类型结果

### Lambda表达式语法
```java
// 单参数
x -> x * 2

// 多参数
(x, y) -> x + y

// 多行语句
x -> {
    int result = x * 2;
    return result + 1;
}

// 无参数
() -> "Hello"
```

### 方法引用
```java
// 静态方法引用
String::valueOf

// 实例方法引用
String::length

// 构造函数引用
ArrayList::new
```

### Stream操作链
```java
list.stream()
    .filter(x -> x > 0)      // 中间操作
    .map(x -> x * 2)         // 中间操作
    .collect(toList());      // 终端操作
```

## 注意事项

1. 所有测试类都使用了`@SpringBootTest`注解，确保Spring Boot测试环境
2. 测试方法使用`System.out.println`输出结果，便于观察学习
3. 代码中包含了详细的中文注释，帮助理解每个概念
4. 建议在IDE中运行测试，可以设置断点进行调试学习

## 扩展学习

完成这些测试后，建议进一步学习：
- Java 9+ 的Stream API新特性
- 响应式编程（Reactor、RxJava）
- 函数式编程库（Vavr）
- 函数式设计模式
- 函数式编程在实际项目中的应用
