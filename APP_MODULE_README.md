# App 模块功能说明

## 概述
App 模块提供了完整的应用管理功能，包括用户应用管理和管理员应用管理。

## 功能列表

### 用户功能
1. **创建应用** - 用户创建新应用（必须填写 initPrompt）
2. **修改应用** - 用户根据 id 修改自己的应用（目前只支持修改应用名称）
3. **删除应用** - 用户根据 id 删除自己的应用
4. **查看应用详情** - 用户根据 id 查看应用详情
5. **分页查询自己的应用列表** - 支持根据名称查询，每页最多 20 个
6. **分页查询精选应用列表** - 支持根据名称查询，每页最多 20 个

### 管理员功能
1. **删除任意应用** - 管理员根据 id 删除任意应用
2. **更新任意应用** - 管理员根据 id 更新任意应用（支持更新应用名称、应用封面、优先级）
3. **分页查询应用列表** - 支持根据除时间外的任何字段查询，每页数量不限
4. **查看应用详情** - 管理员根据 id 查看应用详情

## API 接口

### 用户接口

#### 1. 创建应用
- **URL**: `POST /app/add`
- **权限**: 需要登录
- **参数**: AppAddRequest
- **返回**: 新应用 ID

#### 2. 获取应用详情
- **URL**: `GET /app/get?id={id}`
- **权限**: 公开
- **参数**: id (应用ID)
- **返回**: App 实体

#### 3. 获取应用VO
- **URL**: `GET /app/get/vo?id={id}`
- **权限**: 公开
- **参数**: id (应用ID)
- **返回**: AppVO

#### 4. 更新应用
- **URL**: `POST /app/update`
- **权限**: 需要登录（只能更新自己的应用）
- **参数**: AppUpdateRequest
- **返回**: 是否成功

#### 5. 删除应用
- **URL**: `POST /app/delete`
- **权限**: 需要登录（只能删除自己的应用）
- **参数**: DeleteRequest
- **返回**: 是否成功

#### 6. 分页获取我的应用列表
- **URL**: `POST /app/list/my`
- **权限**: 需要登录
- **参数**: AppQueryRequest
- **返回**: 分页的应用列表（每页最多20个）

#### 7. 分页获取精选应用列表
- **URL**: `POST /app/list/featured`
- **权限**: 公开
- **参数**: AppQueryRequest
- **返回**: 分页的应用列表（每页最多20个，按优先级排序）

### 管理员接口

#### 1. 管理员删除应用
- **URL**: `POST /app/delete/admin`
- **权限**: 需要管理员权限
- **参数**: DeleteRequest
- **返回**: 是否成功

#### 2. 管理员更新应用
- **URL**: `POST /app/update/admin`
- **权限**: 需要管理员权限
- **参数**: AppUpdateRequest
- **返回**: 是否成功

#### 3. 管理员分页获取应用列表
- **URL**: `POST /app/list/page/vo`
- **权限**: 需要管理员权限
- **参数**: AppQueryRequest
- **返回**: 分页的应用列表（数量不限）

#### 4. 管理员查看应用详情
- **URL**: `GET /app/get/admin?id={id}`
- **权限**: 需要管理员权限
- **参数**: id (应用ID)
- **返回**: App 实体

## 数据模型

### App 实体
```java
public class App {
    private Long id;           // 应用ID
    private String appName;    // 应用名称
    private String cover;      // 应用封面
    private String initPrompt; // 应用初始化的 prompt
    private String codeGenType; // 代码生成类型
    private String deployKey;  // 部署标识
    private LocalDateTime deployedTime; // 部署时间
    private Integer priority;  // 优先级
    private Long userId;       // 创建用户ID
    private LocalDateTime editTime;   // 编辑时间
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
    private Integer isDelete;  // 是否删除
}
```

### AppAddRequest
```java
public class AppAddRequest {
    private String appName;    // 应用名称
    private String cover;      // 应用封面
    private String initPrompt; // 应用初始化的 prompt（必填）
    private String codeGenType; // 代码生成类型
    private Integer priority;  // 优先级
}
```

### AppUpdateRequest
```java
public class AppUpdateRequest {
    private Long id;           // 应用ID
    private String appName;    // 应用名称
    private String cover;      // 应用封面
    private Integer priority;  // 优先级
}
```

### AppQueryRequest
```java
public class AppQueryRequest extends PageRequest {
    private Long id;           // 应用ID
    private String appName;    // 应用名称
    private String cover;      // 应用封面
    private String codeGenType; // 代码生成类型
    private String deployKey;  // 部署标识
    private Integer priority;  // 优先级
    private Long userId;       // 创建用户ID
}
```

### AppVO
```java
public class AppVO {
    private Long id;           // 应用ID
    private String appName;    // 应用名称
    private String cover;      // 应用封面
    private String initPrompt; // 应用初始化的 prompt
    private String codeGenType; // 代码生成类型
    private String deployKey;  // 部署标识
    private LocalDateTime deployedTime; // 部署时间
    private Integer priority;  // 优先级
    private Long userId;       // 创建用户ID
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
}
```

## 权限控制

1. **用户权限**: 用户只能操作自己创建的应用
2. **管理员权限**: 管理员可以操作所有应用
3. **公开接口**: 获取应用详情和精选应用列表是公开的

## 业务规则

1. 创建应用时必须填写 `initPrompt`
2. 用户只能修改应用名称
3. 管理员可以修改应用名称、封面和优先级
4. 精选应用列表按优先级降序排列
5. 用户应用列表和精选应用列表每页最多20个
6. 管理员应用列表不限制每页数量

## 文件结构

```
src/main/java/com/xue/aicode/
├── controller/
│   └── AppController.java          # 控制器
├── service/
│   ├── AppService.java             # 服务接口
│   └── impl/
│       └── AppServiceImpl.java     # 服务实现
├── mapper/
│   └── AppMapper.java              # 数据访问层
├── entity/
│   └── App.java                    # 实体类
├── model/
│   ├── dto/app/
│   │   ├── AppAddRequest.java      # 添加请求
│   │   ├── AppUpdateRequest.java   # 更新请求
│   │   └── AppQueryRequest.java    # 查询请求
│   └── vo/
│       └── AppVO.java              # 视图对象
└── test/
    └── AppServiceTest.java         # 测试类
```
