# Knife4j API文档接口名称修改指南

## 概述

本文档介绍如何在Spring Boot项目中为Knife4j API文档中的接口添加中文名称和详细描述。

## 使用的注解

### 1. 控制器级别注解

```java
@Tag(name = "用户管理", description = "用户注册、登录、登出等操作")
@RestController
@RequestMapping("/user")
public class UserController {
    // ...
}
```

- `@Tag`: 用于为控制器添加标签名称和描述
- `name`: 在Knife4j中显示的模块名称
- `description`: 模块的详细描述

### 2. 方法级别注解

```java
@Operation(summary = "用户注册", description = "新用户注册接口")
@ApiResponse(responseCode = "200", description = "注册成功", 
            content = @Content(schema = @Schema(implementation = BaseResponse.class)))
@PostMapping("/register")
public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
    // ...
}
```

- `@Operation`: 为接口方法添加名称和描述
  - `summary`: 接口的简短名称（显示在Knife4j中）
  - `description`: 接口的详细描述
- `@ApiResponse`: 描述接口的响应信息
  - `responseCode`: HTTP状态码
  - `description`: 响应描述
  - `content`: 响应内容结构

### 3. 参数级别注解

```java
public Map<String, Object> hello(
    @Parameter(description = "问候对象名称", example = "World") 
    @RequestParam(defaultValue = "World") String name) {
    // ...
}
```

- `@Parameter`: 为方法参数添加描述
  - `description`: 参数说明
  - `example`: 参数示例值

## 已修改的控制器

### 1. UserController (用户管理)
- **模块名称**: 用户管理
- **接口列表**:
  - 用户注册
  - 获取当前登录用户
  - 用户登录
  - 用户登出

### 2. TestController (测试接口)
- **模块名称**: 测试接口
- **接口列表**:
  - 问候接口
  - 创建测试用户
  - 异常测试
  - 复杂操作测试
  - 限流测试

### 3. HealthController (健康检查)
- **模块名称**: 健康检查
- **接口列表**:
  - 健康检查

## 访问地址

- **Knife4j文档**: http://localhost:8123/api/doc.html
- **OpenAPI JSON**: http://localhost:8123/api/v3/api-docs
- **OpenAPI YAML**: http://localhost:8123/api/v3/api-docs.yaml

## 效果展示

修改后的Knife4j文档将显示：

1. **清晰的模块分组**: 按功能模块分组显示接口
2. **中文接口名称**: 每个接口都有中文名称和描述
3. **详细的参数说明**: 参数有中文描述和示例值
4. **响应信息**: 显示接口的响应结构和状态码

## 常用注解总结

| 注解 | 用途 | 示例 |
|------|------|------|
| `@Tag` | 控制器分组 | `@Tag(name = "用户管理")` |
| `@Operation` | 接口描述 | `@Operation(summary = "用户注册")` |
| `@Parameter` | 参数描述 | `@Parameter(description = "用户名")` |
| `@ApiResponse` | 响应描述 | `@ApiResponse(responseCode = "200")` |
| `@Schema` | 数据结构 | `@Schema(implementation = User.class)` |

## 注意事项

1. 确保项目中已引入Knife4j依赖
2. 注解中的中文会正确显示在Knife4j文档中
3. 建议为所有公开的API接口添加完整的注解信息
4. 定期更新接口描述，保持文档的准确性















