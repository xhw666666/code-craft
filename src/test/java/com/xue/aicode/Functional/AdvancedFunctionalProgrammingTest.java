package com.xue.aicode.Functional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 高级函数式编程学习测试类
 */
@SpringBootTest
public class AdvancedFunctionalProgrammingTest {

    /**
     * 测试函数式编程中的柯里化(Currying)
     */
    @Test
    public void testCurrying() {
        System.out.println("=== 柯里化测试 ===");
        
        // 柯里化：将多参数函数转换为单参数函数链
        Function<Integer, Function<Integer, Function<Integer, Integer>>> curriedAdd = 
            a -> b -> c -> a + b + c;
        
        // 部分应用
        Function<Integer, Function<Integer, Integer>> add10 = curriedAdd.apply(10);
        Function<Integer, Integer> add10And20 = add10.apply(20);
        
        System.out.println("柯里化加法: " + curriedAdd.apply(1).apply(2).apply(3));
        System.out.println("部分应用: " + add10And20.apply(30));
        
        // 实际应用：创建配置函数
        Function<String, Function<Integer, Function<Boolean, Config>>> createConfig = 
            name -> port -> debug -> new Config(name, port, debug);
        
        Function<Integer, Function<Boolean, Config>> createAppConfig = createConfig.apply("MyApp");
        Function<Boolean, Config> createAppConfigWithPort = createAppConfig.apply(8080);
        
        Config config = createAppConfigWithPort.apply(true);
        System.out.println("配置: " + config);
    }

    /**
     * 测试函数式编程中的组合(Composition)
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
     * 测试函数式编程中的惰性求值
     */
    @Test
    public void testLazyEvaluation() {
        System.out.println("\n=== 惰性求值测试 ===");
        
        // 模拟昂贵的计算
        Supplier<String> expensiveOperation = () -> {
            System.out.println("执行昂贵的计算...");
            try {
                Thread.sleep(1000); // 模拟耗时操作
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "计算结果";
        };
        
        // 惰性求值：只有在需要时才执行
        System.out.println("创建操作，但尚未执行...");
        Supplier<String> lazyResult = expensiveOperation;
        
        System.out.println("现在执行操作...");
        String result = lazyResult.get();
        System.out.println("结果: " + result);
        
        // 在Stream中的惰性求值
        List<String> items = Arrays.asList("a", "b", "c", "d", "e");
        Stream<String> lazyStream = items.stream()
                .filter(item -> {
                    System.out.println("过滤: " + item);
                    return item.length() == 1;
                })
                .map(item -> {
                    System.out.println("映射: " + item);
                    return item.toUpperCase();
                });
        
        System.out.println("创建Stream，但尚未执行...");
        System.out.println("现在执行Stream...");
        List<String> streamResult = lazyStream.collect(Collectors.toList());
        System.out.println("Stream结果: " + streamResult);
    }

    /**
     * 测试函数式编程中的模式匹配
     */
    @Test
    public void testPatternMatching() {
        System.out.println("\n=== 模式匹配测试 ===");
        
        // 使用Optional模拟模式匹配
        Function<Object, String> patternMatcher = obj -> {
            if (obj instanceof String) {
                return "字符串: " + obj;
            } else if (obj instanceof Integer) {
                return "整数: " + obj;
            } else if (obj instanceof List) {
                return "列表: " + obj;
            } else {
                return "未知类型: " + obj.getClass().getSimpleName();
            }
        };
        
        System.out.println(patternMatcher.apply("hello"));
        System.out.println(patternMatcher.apply(42));
        System.out.println(patternMatcher.apply(Arrays.asList(1, 2, 3)));
        System.out.println(patternMatcher.apply(new Date()));
        
        // 使用Predicate进行条件匹配
        List<Object> items = Arrays.asList("hello", 42, Arrays.asList(1, 2, 3), new Date());
        
        Map<Predicate<Object>, Function<Object, String>> patterns = new LinkedHashMap<>();
        patterns.put(obj -> obj instanceof String, obj -> "字符串: " + obj);
        patterns.put(obj -> obj instanceof Integer, obj -> "整数: " + obj);
        patterns.put(obj -> obj instanceof List, obj -> "列表: " + obj);
        patterns.put(obj -> true, obj -> "默认: " + obj.getClass().getSimpleName());
        
        items.forEach(item -> {
            String result = patterns.entrySet().stream()
                    .filter(entry -> entry.getKey().test(item))
                    .findFirst()
                    .map(entry -> entry.getValue().apply(item))
                    .orElse("未匹配");
            System.out.println(result);
        });
    }

    /**
     * 测试函数式编程中的Monad
     */
    @Test
    public void testMonadPattern() {
        System.out.println("\n=== Monad模式测试 ===");
        
        // Optional作为Monad
        Optional<String> optional1 = Optional.of("hello");
        Optional<String> optional2 = Optional.empty();
        
        // flatMap操作
        Optional<String> result1 = optional1
                .flatMap(str -> Optional.of(str.toUpperCase()))
                .flatMap(str -> Optional.of(str + " WORLD"));
        
        Optional<String> result2 = optional2
                .flatMap(str -> Optional.of(str.toUpperCase()))
                .flatMap(str -> Optional.of(str + " WORLD"));
        
        System.out.println("Optional结果1: " + result1.orElse("空"));
        System.out.println("Optional结果2: " + result2.orElse("空"));
        
        // Stream作为Monad
        List<String> words = Arrays.asList("hello", "world", "java", "functional");
        
        List<String> streamResult = words.stream()
                .flatMap(word -> Arrays.stream(word.split("")))
                .flatMap(letter -> Arrays.asList(letter, letter.toUpperCase()).stream())
                .collect(Collectors.toList());
        
        System.out.println("Stream结果: " + streamResult);
    }

    /**
     * 测试函数式编程中的记忆化(Memoization)
     */
    @Test
    public void testMemoization() {
        System.out.println("\n=== 记忆化测试 ===");
        
        // 简单的记忆化实现
        Map<Integer, Long> cache = new HashMap<>();
        
        // 使用匿名内部类避免Lambda中的this引用问题
        Function<Integer, Long> fibonacci = new Function<Integer, Long>() {
            @Override
            public Long apply(Integer n) {
                if (cache.containsKey(n)) {
                    System.out.println("从缓存获取: " + n);
                    return cache.get(n);
                }
                
                System.out.println("计算: " + n);
                long result;
                if (n <= 1) {
                    result = n;
                } else {
                    result = this.apply(n - 1) + this.apply(n - 2);
                }
                
                cache.put(n, result);
                return result;
            }
        };
        
        System.out.println("斐波那契(5): " + fibonacci.apply(5));
        System.out.println("斐波那契(5): " + fibonacci.apply(5)); // 从缓存获取
        System.out.println("斐波那契(6): " + fibonacci.apply(6));
    }

    /**
     * 测试函数式编程中的部分应用
     */
    @Test
    public void testPartialApplication() {
        System.out.println("\n=== 部分应用测试 ===");
        
        // 三参数函数
        TriFunction<String, Integer, Boolean, String> createMessage = 
            (name, age, isActive) -> String.format("用户: %s, 年龄: %d, 状态: %s", 
                name, age, isActive ? "活跃" : "非活跃");
        
        // 部分应用：固定第一个参数
        BiFunction<Integer, Boolean, String> createUserMessage = 
            (age, isActive) -> createMessage.apply("张三", age, isActive);
        
        // 部分应用：固定前两个参数
        Function<Boolean, String> createActiveUserMessage = 
            isActive -> createUserMessage.apply(25, isActive);
        
        System.out.println("完整应用: " + createMessage.apply("李四", 30, true));
        System.out.println("部分应用1: " + createUserMessage.apply(25, false));
        System.out.println("部分应用2: " + createActiveUserMessage.apply(true));
    }

    /**
     * 测试函数式编程中的管道模式
     */
    @Test
    public void testPipelinePattern() {
        System.out.println("\n=== 管道模式测试 ===");
        
        // 定义处理步骤
        Function<String, String> step1 = str -> str.trim();
        Function<String, String> step2 = str -> str.replace(" ", "_");
        Function<String, String> step3 = str -> str.toUpperCase();
        Function<String, String> step4 = str -> "处理结果: " + str;
        
        // 构建管道
        Function<String, String> pipeline = step1
                .andThen(step2)
                .andThen(step3)
                .andThen(step4);
        
        String result = pipeline.apply("  hello world  ");
        System.out.println("管道处理结果: " + result);
        
        // 条件管道
        Predicate<String> shouldUpperCase = str -> str.length() > 5;
        
        Function<String, String> conditionalPipeline = step1
                .andThen(step2)
                .andThen(str -> shouldUpperCase.test(str) ? step3.apply(str) : str)
                .andThen(step4);
        
        System.out.println("条件管道(长字符串): " + conditionalPipeline.apply("  hello world  "));
        System.out.println("条件管道(短字符串): " + conditionalPipeline.apply("  hi  "));
    }

    /**
     * 测试函数式编程中的错误处理
     */
    @Test
    public void testFunctionalErrorHandling() {
        System.out.println("\n=== 函数式错误处理测试 ===");
        
        // Either模式模拟 - 使用静态内部类避免this引用问题
        Either<String, Integer> either1 = Either.right(42);
        Either<String, Integer> either2 = Either.left("错误信息");
        
        // 安全解析函数
        Function<String, Either<String, Integer>> safeParseInt = str -> {
            try {
                return Either.right(Integer.parseInt(str));
            } catch (NumberFormatException e) {
                return Either.left("无法解析: " + str);
            }
        };
        
        // 安全除法函数
        Function<Integer, Either<String, Double>> safeDivide = divisor -> {
            if (divisor == 0) {
                return Either.left("除数不能为零");
            }
            return Either.right(100.0 / divisor);
        };
        
        // 组合操作
        List<String> inputs = Arrays.asList("10", "abc", "0", "5");
        
        inputs.forEach(input -> {
            Either<String, Double> result = safeParseInt.apply(input)
                    .flatMap(safeDivide);
            
            if (result.isRight()) {
                System.out.println(input + " -> " + result.getRight());
            } else {
                System.out.println(input + " -> 错误: " + result.getLeft());
            }
        });
    }

    // 静态内部类 - Either模式实现
    static class Either<L, R> {
        private final L left;
        private final R right;
        private final boolean isLeft;
        
        private Either(L left, R right, boolean isLeft) {
            this.left = left;
            this.right = right;
            this.isLeft = isLeft;
        }
        
        public static <L, R> Either<L, R> left(L value) {
            return new Either<>(value, null, true);
        }
        
        public static <L, R> Either<L, R> right(R value) {
            return new Either<>(null, value, false);
        }
        
        public boolean isLeft() { return isLeft; }
        public boolean isRight() { return !isLeft; }
        public L getLeft() { return left; }
        public R getRight() { return right; }
        
        public <T> Either<L, T> map(Function<R, T> mapper) {
            return isLeft ? Either.<L, T>left(left) : Either.<L, T>right(mapper.apply(right));
        }
        
        public <T> Either<L, T> flatMap(Function<R, Either<L, T>> mapper) {
            return isLeft ? Either.<L, T>left(left) : mapper.apply(right);
        }
    }

    // 辅助类
    static class Config {
        private String name;
        private int port;
        private boolean debug;
        
        public Config(String name, int port, boolean debug) {
            this.name = name;
            this.port = port;
            this.debug = debug;
        }
        
        @Override
        public String toString() {
            return String.format("Config{name='%s', port=%d, debug=%s}", name, port, debug);
        }
    }
    
    // 三参数函数式接口
    @FunctionalInterface
    interface TriFunction<T, U, V, R> {
        R apply(T t, U u, V v);
    }
}
