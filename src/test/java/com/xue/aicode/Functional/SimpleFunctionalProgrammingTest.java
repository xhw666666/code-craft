package com.xue.aicode.Functional;

import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * 简单的函数式编程学习测试类（不依赖Spring Boot）
 */
public class SimpleFunctionalProgrammingTest {

    /**
     * 测试基本的函数式接口
     */
    @Test
    public void testBasicFunctionalInterfaces() {
        System.out.println("=== 基本函数式接口测试 ===");
        
        // 1. Function<T, R> - 接收T类型参数，返回R类型结果
        Function<String, Integer> stringToLength = str -> str.length();
        System.out.println("字符串长度: " + stringToLength.apply("Hello World"));
        
        // 2. Predicate<T> - 接收T类型参数，返回boolean
        Predicate<String> isLongString = str -> str.length() > 10;
        System.out.println("是否长字符串: " + isLongString.test("Hello World"));
        
        // 3. Consumer<T> - 接收T类型参数，无返回值
        Consumer<String> printUpperCase = str -> System.out.println("大写: " + str.toUpperCase());
        printUpperCase.accept("hello world");
        
        // 4. Supplier<T> - 无参数，返回T类型结果
        Supplier<Double> randomNumber = () -> Math.random();
        System.out.println("随机数: " + randomNumber.get());
    }

    /**
     * 测试Lambda表达式在集合操作中的应用
     */
    @Test
    public void testLambdaWithCollections() {
        System.out.println("\n=== Lambda表达式在集合操作中的应用 ===");
        
        List<String> names = Arrays.asList("Alice", "Bob", "Charlie", "David", "Eve");
        
        // 使用Lambda表达式进行过滤
        List<String> longNames = names.stream()
                .filter(name -> name.length() > 4)
                .collect(Collectors.toList());
        System.out.println("长名字: " + longNames);
        
        // 使用Lambda表达式进行映射
        List<Integer> nameLengths = names.stream()
                .map(String::length)
                .collect(Collectors.toList());
        System.out.println("名字长度: " + nameLengths);
        
        // 使用Lambda表达式进行排序
        List<String> sortedNames = names.stream()
                .sorted((a, b) -> a.compareTo(b))
                .collect(Collectors.toList());
        System.out.println("排序后: " + sortedNames);
        
        // 使用Lambda表达式进行归约
        String concatenated = names.stream()
                .reduce("", (a, b) -> a + " " + b);
        System.out.println("连接后: " + concatenated.trim());
    }

    /**
     * 测试方法引用
     */
    @Test
    public void testMethodReferences() {
        System.out.println("\n=== 方法引用测试 ===");
        
        List<String> words = Arrays.asList("hello", "world", "java", "functional");
        
        // 静态方法引用
        List<String> upperCase = words.stream()
                .map(String::toUpperCase)
                .collect(Collectors.toList());
        System.out.println("转大写: " + upperCase);
        
        // 实例方法引用
        List<Integer> lengths = words.stream()
                .map(String::length)
                .collect(Collectors.toList());
        System.out.println("长度: " + lengths);
        
        // 构造函数引用
        List<String> newStrings = words.stream()
                .map(String::new)
                .collect(Collectors.toList());
        System.out.println("新字符串: " + newStrings);
    }

    /**
     * 测试自定义函数式接口
     */
    @Test
    public void testCustomFunctionalInterfaces() {
        System.out.println("\n=== 自定义函数式接口测试 ===");
        
        // 自定义函数式接口：字符串处理器
        @FunctionalInterface
        interface StringProcessor {
            String process(String input);
        }
        
        // 使用Lambda表达式实现
        StringProcessor upperCase = str -> str.toUpperCase();
        StringProcessor reverse = str -> new StringBuilder(str).reverse().toString();
        StringProcessor addPrefix = str -> "处理后的: " + str;
        
        String testString = "hello world";
        System.out.println("原字符串: " + testString);
        System.out.println("转大写: " + upperCase.process(testString));
        System.out.println("反转: " + reverse.process(testString));
        System.out.println("加前缀: " + addPrefix.process(testString));
        
        // 方法引用
        StringProcessor trim = String::trim;
        System.out.println("去空格: " + trim.process("  hello world  "));
    }

    /**
     * 测试Optional与Lambda表达式的结合
     */
    @Test
    public void testOptionalWithLambda() {
        System.out.println("\n=== Optional与Lambda表达式结合测试 ===");
        
        // 模拟可能为空的数据
        Optional<String> optional1 = Optional.of("Hello World");
        Optional<String> optional2 = Optional.empty();
        
        // 使用Lambda表达式处理Optional
        optional1.ifPresent(str -> System.out.println("存在值: " + str));
        optional2.ifPresent(str -> System.out.println("这行不会执行"));
        
        // 使用orElseGet提供默认值
        String result1 = optional1.orElseGet(() -> "默认值");
        String result2 = optional2.orElseGet(() -> "默认值");
        System.out.println("结果1: " + result1);
        System.out.println("结果2: " + result2);
        
        // 使用map进行转换
        Optional<Integer> length = optional1.map(String::length);
        length.ifPresent(len -> System.out.println("长度: " + len));
    }

    /**
     * 测试Lambda表达式的闭包特性
     */
    @Test
    public void testLambdaClosure() {
        System.out.println("\n=== Lambda表达式的闭包特性测试 ===");
        
        int factor = 10;
        
        // Lambda表达式捕获外部变量
        Function<Integer, Integer> multiplier = x -> x * factor;
        
        System.out.println("5 * " + factor + " = " + multiplier.apply(5));
        
        // 注意：捕获的变量必须是final或effectively final
        // factor = 20; // 这行会编译错误
        
        // 使用数组来模拟可变状态
        int[] counter = {0};
        Supplier<Integer> incrementer = () -> ++counter[0];
        
        System.out.println("计数器: " + incrementer.get());
        System.out.println("计数器: " + incrementer.get());
        System.out.println("计数器: " + incrementer.get());
    }

    /**
     * 测试Stream API的基本操作
     */
    @Test
    public void testStreamApiBasics() {
        System.out.println("\n=== Stream API基本操作测试 ===");
        
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        // 过滤偶数
        List<Integer> evenNumbers = numbers.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
        System.out.println("偶数: " + evenNumbers);
        
        // 平方每个数
        List<Integer> squares = numbers.stream()
                .map(n -> n * n)
                .collect(Collectors.toList());
        System.out.println("平方: " + squares);
        
        // 求和
        int sum = numbers.stream()
                .reduce(0, Integer::sum);
        System.out.println("总和: " + sum);
        
        // 找到最大值
        Optional<Integer> max = numbers.stream()
                .max(Integer::compareTo);
        System.out.println("最大值: " + max.orElse(-1));
    }

    /**
     * 测试函数组合
     */
    @Test
    public void testFunctionComposition() {
        System.out.println("\n=== 函数组合测试 ===");
        
        // 基础函数
        Function<String, String> trim = String::trim;
        Function<String, String> toUpperCase = String::toUpperCase;
        Function<String, String> addPrefix = str -> "处理后的: " + str;
        
        // 函数组合
        Function<String, String> pipeline = trim
                .andThen(toUpperCase)
                .andThen(addPrefix);
        
        String result = pipeline.apply("  hello world  ");
        System.out.println("函数组合结果: " + result);
        
        // 使用compose进行反向组合
        Function<String, String> reversePipeline = addPrefix
                .compose(toUpperCase)
                .compose(trim);
        
        String reverseResult = reversePipeline.apply("  hello world  ");
        System.out.println("反向组合结果: " + reverseResult);
    }

    /**
     * 测试高阶函数
     */
    @Test
    public void testHigherOrderFunctions() {
        System.out.println("\n=== 高阶函数测试 ===");
        
        // 高阶函数：接收函数作为参数
        Function<Function<String, String>, String> applyFunction = 
            func -> func.apply("hello world");
        
        // 使用不同的函数
        String result1 = applyFunction.apply(String::toUpperCase);
        String result2 = applyFunction.apply(str -> str.replace(" ", "_"));
        String result3 = applyFunction.apply(str -> str.substring(0, 5));
        
        System.out.println("转大写: " + result1);
        System.out.println("替换空格: " + result2);
        System.out.println("截取前5位: " + result3);
    }

    /**
     * 测试Lambda表达式在比较器中的应用
     */
    @Test
    public void testLambdaWithComparators() {
        System.out.println("\n=== Lambda表达式在比较器中的应用 ===");
        
        List<Person> people = Arrays.asList(
            new Person("Alice", 25),
            new Person("Bob", 30),
            new Person("Charlie", 20),
            new Person("David", 35)
        );
        
        // 按年龄排序
        List<Person> sortedByAge = people.stream()
                .sorted((p1, p2) -> Integer.compare(p1.getAge(), p2.getAge()))
                .collect(Collectors.toList());
        System.out.println("按年龄排序: " + sortedByAge);
        
        // 按姓名排序
        List<Person> sortedByName = people.stream()
                .sorted((p1, p2) -> p1.getName().compareTo(p2.getName()))
                .collect(Collectors.toList());
        System.out.println("按姓名排序: " + sortedByName);
        
        // 使用Comparator.comparing
        List<Person> sortedByAgeMethod = people.stream()
                .sorted(Comparator.comparing(Person::getAge))
                .collect(Collectors.toList());
        System.out.println("使用方法引用按年龄排序: " + sortedByAgeMethod);
    }

    // 辅助类
    static class Person {
        private String name;
        private int age;
        
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
        
        public String getName() { return name; }
        public int getAge() { return age; }
        
        @Override
        public String toString() {
            return name + "(" + age + ")";
        }
    }
}
