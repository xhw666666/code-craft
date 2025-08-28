package com.xue.aicode;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * Stream API学习测试类
 */
@SpringBootTest
public class StreamApiLearningTest {

    /**
     * 测试Stream的基本操作
     */
    @Test
    public void testBasicStreamOperations() {
        System.out.println("=== Stream基本操作测试 ===");
        
        List<String> names = Arrays.asList("Alice", "Bob", "Charlie", "David", "Eve", "Frank");
        
        // 1. 过滤操作
        List<String> longNames = names.stream()
                .filter(name -> name.length() > 4)
                .collect(Collectors.toList());
        System.out.println("长名字: " + longNames);
        
        // 2. 映射操作
        List<Integer> nameLengths = names.stream()
                .map(String::length)
                .collect(Collectors.toList());
        System.out.println("名字长度: " + nameLengths);
        
        // 3. 排序操作
        List<String> sortedNames = names.stream()
                .sorted()
                .collect(Collectors.toList());
        System.out.println("排序后: " + sortedNames);
        
        // 4. 限制和跳过
        List<String> firstThree = names.stream()
                .limit(3)
                .collect(Collectors.toList());
        System.out.println("前三个: " + firstThree);
        
        List<String> skipFirstTwo = names.stream()
                .skip(2)
                .collect(Collectors.toList());
        System.out.println("跳过前两个: " + skipFirstTwo);
    }

    /**
     * 测试Stream的终端操作
     */
    @Test
    public void testTerminalOperations() {
        System.out.println("\n=== Stream终端操作测试 ===");
        
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        // 1. forEach - 遍历
        System.out.print("遍历: ");
        numbers.stream().forEach(n -> System.out.print(n + " "));
        System.out.println();
        
        // 2. count - 计数
        long count = numbers.stream().count();
        System.out.println("总数: " + count);
        
        // 3. anyMatch - 是否存在满足条件的元素
        boolean hasEven = numbers.stream().anyMatch(n -> n % 2 == 0);
        System.out.println("是否有偶数: " + hasEven);
        
        // 4. allMatch - 是否所有元素都满足条件
        boolean allPositive = numbers.stream().allMatch(n -> n > 0);
        System.out.println("是否都为正数: " + allPositive);
        
        // 5. noneMatch - 是否没有元素满足条件
        boolean noneNegative = numbers.stream().noneMatch(n -> n < 0);
        System.out.println("是否没有负数: " + noneNegative);
        
        // 6. findFirst - 找到第一个元素
        Optional<Integer> first = numbers.stream().findFirst();
        System.out.println("第一个元素: " + first.orElse(-1));
        
        // 7. findAny - 找到任意一个元素
        Optional<Integer> any = numbers.stream().findAny();
        System.out.println("任意元素: " + any.orElse(-1));
    }

    /**
     * 测试Stream的归约操作
     */
    @Test
    public void testReductionOperations() {
        System.out.println("\n=== Stream归约操作测试 ===");
        
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
        
        // 1. reduce - 归约
        Optional<Integer> sum = numbers.stream().reduce(Integer::sum);
        System.out.println("求和: " + sum.orElse(0));
        
        // 2. reduce with identity - 带初始值的归约
        Integer product = numbers.stream().reduce(1, (a, b) -> a * b);
        System.out.println("乘积: " + product);
        
        // 3. reduce with combiner - 带组合器的归约
        Integer max = numbers.stream().reduce(Integer.MIN_VALUE, Integer::max);
        System.out.println("最大值: " + max);
        
        // 4. collect - 收集到集合
        List<Integer> doubled = numbers.stream()
                .map(n -> n * 2)
                .collect(Collectors.toList());
        System.out.println("翻倍后: " + doubled);
        
        // 5. collect to specific collection
        Set<Integer> numberSet = numbers.stream()
                .collect(Collectors.toSet());
        System.out.println("转换为Set: " + numberSet);
    }

    /**
     * 测试Stream的收集器
     */
    @Test
    public void testCollectors() {
        System.out.println("\n=== Stream收集器测试 ===");
        
        List<Person> people = Arrays.asList(
            new Person("Alice", 25, "Engineer"),
            new Person("Bob", 30, "Manager"),
            new Person("Charlie", 35, "Engineer"),
            new Person("David", 28, "Designer"),
            new Person("Eve", 32, "Manager")
        );
        
        // 1. 收集到Map
        Map<String, Integer> nameToAge = people.stream()
                .collect(Collectors.toMap(Person::getName, Person::getAge));
        System.out.println("姓名到年龄的映射: " + nameToAge);
        
        // 2. 按条件分组
        Map<String, List<Person>> groupedByJob = people.stream()
                .collect(Collectors.groupingBy(Person::getJob));
        System.out.println("按工作分组: " + groupedByJob);
        
        // 3. 分区
        Map<Boolean, List<Person>> partitionedByAge = people.stream()
                .collect(Collectors.partitioningBy(p -> p.getAge() > 30));
        System.out.println("按年龄分区: " + partitionedByAge);
        
        // 4. 统计信息
        IntSummaryStatistics ageStats = people.stream()
                .mapToInt(Person::getAge)
                .summaryStatistics();
        System.out.println("年龄统计: " + ageStats);
        
        // 5. 连接字符串
        String allNames = people.stream()
                .map(Person::getName)
                .collect(Collectors.joining(", "));
        System.out.println("所有姓名: " + allNames);
    }

    /**
     * 测试Stream的并行处理
     */
    @Test
    public void testParallelStream() {
        System.out.println("\n=== Stream并行处理测试 ===");
        
        List<Integer> numbers = IntStream.range(1, 1000000).boxed().collect(Collectors.toList());
        
        // 串行处理
        long startTime = System.currentTimeMillis();
        long serialSum = numbers.stream()
                .mapToLong(Integer::longValue)
                .sum();
        long serialTime = System.currentTimeMillis() - startTime;
        System.out.println("串行求和: " + serialSum + ", 耗时: " + serialTime + "ms");
        
        // 并行处理
        startTime = System.currentTimeMillis();
        long parallelSum = numbers.parallelStream()
                .mapToLong(Integer::longValue)
                .sum();
        long parallelTime = System.currentTimeMillis() - startTime;
        System.out.println("并行求和: " + parallelSum + ", 耗时: " + parallelTime + "ms");
        
        System.out.println("性能提升: " + (double) serialTime / parallelTime + "倍");
    }

    /**
     * 测试Stream的中间操作
     */
    @Test
    public void testIntermediateOperations() {
        System.out.println("\n=== Stream中间操作测试 ===");
        
        List<String> words = Arrays.asList("hello", "world", "java", "stream", "api", "functional");
        
        // 1. distinct - 去重
        List<String> distinctWords = words.stream()
                .distinct()
                .collect(Collectors.toList());
        System.out.println("去重后: " + distinctWords);
        
        // 2. sorted - 排序
        List<String> sortedWords = words.stream()
                .sorted()
                .collect(Collectors.toList());
        System.out.println("排序后: " + sortedWords);
        
        // 3. peek - 查看元素（调试用）
        List<String> processedWords = words.stream()
                .peek(word -> System.out.println("处理: " + word))
                .map(String::toUpperCase)
                .peek(word -> System.out.println("处理后: " + word))
                .collect(Collectors.toList());
        System.out.println("最终结果: " + processedWords);
        
        // 4. flatMap - 扁平化映射
        List<String> characters = words.stream()
                .flatMap(word -> Arrays.stream(word.split("")))
                .distinct()
                .collect(Collectors.toList());
        System.out.println("所有字符: " + characters);
    }

    /**
     * 测试Stream的数值流
     */
    @Test
    public void testNumericStreams() {
        System.out.println("\n=== Stream数值流测试 ===");
        
        // 1. IntStream
        int sum = IntStream.range(1, 11).sum();
        System.out.println("1到10的和: " + sum);
        
        double average = IntStream.range(1, 11).average().orElse(0.0);
        System.out.println("1到10的平均值: " + average);
        
        // 2. LongStream
        long factorial = LongStream.rangeClosed(1, 5).reduce(1, (a, b) -> a * b);
        System.out.println("5的阶乘: " + factorial);
        
        // 3. DoubleStream
        double[] doubles = {1.1, 2.2, 3.3, 4.4, 5.5};
        double sumOfSquares = Arrays.stream(doubles)
                .map(d -> d * d)
                .sum();
        System.out.println("平方和: " + sumOfSquares);
        
        // 4. 从对象流转换为数值流
        List<String> numbers = Arrays.asList("1", "2", "3", "4", "5");
        int sumOfNumbers = numbers.stream()
                .mapToInt(Integer::parseInt)
                .sum();
        System.out.println("字符串数字的和: " + sumOfNumbers);
    }

    /**
     * 测试Stream的无限流
     */
    @Test
    public void testInfiniteStreams() {
        System.out.println("\n=== Stream无限流测试 ===");
        
        // 1. 生成无限流
        List<Integer> firstTen = Stream.generate(() -> (int) (Math.random() * 100))
                .limit(10)
                .collect(Collectors.toList());
        System.out.println("10个随机数: " + firstTen);
        
        // 2. 迭代无限流
        List<Integer> fibonacci = Stream.iterate(new int[]{0, 1}, f -> new int[]{f[1], f[0] + f[1]})
                .map(f -> f[0])
                .limit(10)
                .collect(Collectors.toList());
        System.out.println("斐波那契数列: " + fibonacci);
        
        // 3. 条件迭代
        List<Integer> powersOfTwo = Stream.iterate(1, n -> n < 1000, n -> n * 2)
                .collect(Collectors.toList());
        System.out.println("2的幂: " + powersOfTwo);
    }

    /**
     * 测试Stream的复杂操作
     */
    @Test
    public void testComplexStreamOperations() {
        System.out.println("\n=== Stream复杂操作测试 ===");
        
        List<Order> orders = Arrays.asList(
            new Order("A001", Arrays.asList(new Item("Book", 29.99), new Item("Pen", 5.99))),
            new Order("A002", Arrays.asList(new Item("Laptop", 999.99))),
            new Order("A003", Arrays.asList(new Item("Coffee", 3.99), new Item("Muffin", 2.99), new Item("Tea", 1.99)))
        );
        
        // 1. 计算所有订单的总价值
        double totalValue = orders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(Item::getPrice)
                .sum();
        System.out.println("总价值: $" + totalValue);
        
        // 2. 找到最贵的商品
        Optional<Item> mostExpensive = orders.stream()
                .flatMap(order -> order.getItems().stream())
                .max(Comparator.comparing(Item::getPrice));
        System.out.println("最贵的商品: " + mostExpensive.orElse(null));
        
        // 3. 按订单统计商品数量
        Map<String, Long> itemsPerOrder = orders.stream()
                .collect(Collectors.toMap(
                    Order::getOrderId,
                    order -> (long) order.getItems().size()
                ));
        System.out.println("每个订单的商品数量: " + itemsPerOrder);
        
        // 4. 找到包含特定商品的订单
        List<Order> ordersWithBook = orders.stream()
                .filter(order -> order.getItems().stream()
                        .anyMatch(item -> item.getName().equals("Book")))
                .collect(Collectors.toList());
        System.out.println("包含书的订单: " + ordersWithBook);
    }

    // 辅助类
    static class Person {
        private String name;
        private int age;
        private String job;
        
        public Person(String name, int age, String job) {
            this.name = name;
            this.age = age;
            this.job = job;
        }
        
        public String getName() { return name; }
        public int getAge() { return age; }
        public String getJob() { return job; }
        
        @Override
        public String toString() {
            return name + "(" + age + ", " + job + ")";
        }
    }
    
    static class Item {
        private String name;
        private double price;
        
        public Item(String name, double price) {
            this.name = name;
            this.price = price;
        }
        
        public String getName() { return name; }
        public double getPrice() { return price; }
        
        @Override
        public String toString() {
            return name + "($" + price + ")";
        }
    }
    
    static class Order {
        private String orderId;
        private List<Item> items;
        
        public Order(String orderId, List<Item> items) {
            this.orderId = orderId;
            this.items = items;
        }
        
        public String getOrderId() { return orderId; }
        public List<Item> getItems() { return items; }
        
        @Override
        public String toString() {
            return orderId + ": " + items;
        }
    }
}
