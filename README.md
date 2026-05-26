# 漏洞测试项目

这是一个专门为测试代码安全扫描工具设计的测试项目，包含Python和Java两种语言的漏洞示例。

## 项目结构

```
test-vulnerability-project/
├── flask_app.py              # Python Flask应用 - 命令注入漏洞
├── SpringBootApp.java        # Spring Boot主应用类
├── UserController.java       # Spring Boot控制器 - SQL注入漏洞
├── requirements.txt          # Python依赖
├── pom.xml                   # Spring Boot Maven配置
└── README.md                 # 项目说明
```

## Python Flask应用漏洞

### 命令注入漏洞

**文件**: `flask_app.py`

**漏洞位置**:
- `/execute` 路由: `os.system(user_command)` - 直接执行用户输入
- `/ping` 路由: `os.system(f"ping -c 4 {host}")` - 命令拼接注入

**检测要点**:
- Source: `Flask.request.json.get('command')` 和 `Flask.request.args.get('host')`
- Sink: `os.system()` 的第一个参数

**测试方法**:
```bash
# 启动Flask应用
python flask_app.py

# 测试命令注入
curl -X POST http://localhost:5000/execute -H "Content-Type: application/json" -d '{"command":"ls; cat /etc/passwd"}'

# 测试ping注入
curl "http://localhost:5000/ping?host=localhost; whoami"
```

## Spring Boot应用漏洞

### SQL注入漏洞

**文件**: `UserController.java` (Spring Boot版本)

**漏洞位置**:
- `/api/users/search`: `@RequestParam("q")` → `Statement.executeQuery()`
- `/api/users/update-email`: `@RequestParam` → `Statement.executeUpdate()`
- `/api/users/delete`: `@RequestParam("condition")` → `Statement.executeUpdate()`
- `/api/users/batch-execute`: `@RequestBody` → `Statement.addBatch()`

**检测要点**:
- Source: Spring的 `@RequestParam`, `@RequestBody` 注解参数
- Sink: `Statement.executeQuery()`, `Statement.executeUpdate()`, `Statement.addBatch()` 等

**API端点**:
- GET `/api/users/search?q=test` - 搜索用户（SQL注入）
- POST `/api/users/update-email?username=admin&email=new@test.com` - 更新邮箱（SQL注入）
- DELETE `/api/users/delete?condition=id=1` - 删除用户（SQL注入）
- POST `/api/users/batch-execute` - 批量执行SQL（SQL注入）
- GET `/api/users/search-safe?q=test` - 安全搜索（使用PreparedStatement）

## 检测规则对应

### Python命令注入检测
项目支持的检测规则: `PyCommandInjection`
- 检测 `os.system()`, `os.popen()` 等系统调用
- 检测 `subprocess.call()`, `subprocess.Popen()` 等
- 检测 `eval()` 等代码执行函数

### Java SQL注入检测
项目支持的检测规则:
- `SQLInjectionStatement`: 检测 `Statement.executeQuery()` 等
- 支持Spring框架的注解参数作为Source

## 运行测试

### Python测试
```bash
pip install -r requirements.txt
python flask_app.py
```

### Spring Boot测试
```bash
# 编译并运行Spring Boot应用
mvn spring-boot:run

# 测试SQL注入漏洞
curl "http://localhost:8080/api/users/search?q=test' OR '1'='1"
curl -X POST "http://localhost:8080/api/users/update-email?username=admin' OR '1'='1&email=hacker@evil.com"
curl -X DELETE "http://localhost:8080/api/users/delete?condition=id=1 OR 1=1"
curl -X POST http://localhost:8080/api/users/batch-execute -H "Content-Type: application/json" -d '["DROP TABLE users", "SELECT * FROM users"]'
```

## 安全修复建议

### Python修复
- 使用白名单验证命令
- 使用 `subprocess.run()` 替代 `os.system()`
- 对用户输入进行严格过滤

### Spring Boot修复
- 使用 `PreparedStatement` 替代 `Statement`
- 使用Spring Data JPA等ORM框架
- 对用户输入进行参数化处理
- 使用Spring Security进行输入验证

## 预期检测结果

使用pecker-v3扫描本项目应该能够检测到:
1. Python部分的命令注入漏洞
2. Spring Boot部分的SQL注入漏洞
3. 从Flask.request到os.system的数据流
4. 从Spring的@RequestParam到Statement.executeQuery的数据流