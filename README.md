# 高校选课系统

依据《WEB应用开发》实验指南（一）接口契约 v1.1 实现。功能包括学生登录、Session 会话保持、浏览剩余名额大于 0 的课程。无注册、选课、退课和管理员功能。

## 环境

| 项目 | 版本 |
| --- | --- |
| Java | JDK 17，编译目标 17 |
| Maven | 3.9.x；本机验证 3.9.16 |
| Tomcat | Apache Tomcat 10.1.62 |
| Servlet | Jakarta Servlet 6.0，provided |
| 数据库 | MySQL Community Server 8.4.7，独立运行 |
| 数据库驱动 | com.mysql:mysql-connector-j:8.3.0 |
| 前端 | 原生 HTML / CSS / JavaScript / Fetch，无 CDN |

仅 Servlet API、数据库驱动及驱动必要传递依赖为应用依赖，无第三方应用框架、JSON 库或连接池。Servlet 使用注解映射，无 web.xml。

## 运行步骤（Windows PowerShell）

1. 安装并检查 JDK 17、Maven 3.9.x，执行 `java -version`、`mvn -v`；确认 Maven 使用 Java 17。
2. 下载并解压 [Tomcat 10.1.62](https://archive.apache.org/dist/tomcat/tomcat-10/v10.1.62/bin/)。
3. 按 [db/README.md](db/README.md) 初始化 MySQL，建立实验专用账号，并设置 `COURSE_DB_URL`、`COURSE_DB_USER`、`COURSE_DB_PASSWORD`。配置必须传给启动 Tomcat 的进程。
4. 在本 README 所在目录构建：

   ```powershell
   mvn clean package
   ```

   应生成 `target/course-system.war`。首次构建需要联网下载 Maven 依赖。
5. 停止 Tomcat，将 WAR 复制到其 `webapps/`。若此前已部署本应用，确认路径后清理旧的 `course-system` 展开目录及旧 WAR，再部署新 WAR，避免混用旧版本。不要删除其他应用。
6. 在设置过数据库环境变量的同一个终端启动：

   ```powershell
   & 'C:\你的Tomcat路径\bin\catalina.bat' run
   ```

7. 浏览器访问 <http://localhost:8080/course-system/index.html>。端口按实际 Tomcat 配置调整。不要双击 HTML 用 file 协议打开，也不需要额外前端服务。

## 虚构测试账号

| 学号 | 姓名 | 密码 |
| --- | --- | --- |
| 20260001 | 张三 | demo123 |
| 20260002 | 李四 | demo456 |

以上是指南指定的教学账号，不是数据库连接账号。教学密码按指南明文存储，仅供实验。

初始数据库包含 CS001、CS002、CS003、CS004 四门课程。CS003 满员；页面应按编号升序展示 CS001、CS002、CS004。

## 四层职责与目录

```text
src/main/webapp/                  View：表单、Fetch、渲染和提示
src/main/java/edu/course/
  controller/                    Controller：Servlet、参数、会话、状态码、JSON
  service/                       Service：账号验证和 remaining > 0 筛选
  dao/                           DAO：环境变量、JDBC、参数化查询、映射及资源释放
  model/                         指南规定的三个公共 record，保持契约不变
db/                              数据库初始化脚本和配置说明
```

调用方向为 View → Controller → Service → DAO → MySQL。Controller 仅创建 DAO 以组装依赖，请求业务只调用 Service。DAO 每次查询真实访问数据库，返回所有课程；不验证密码、不筛选可选课程。Service 不引用 Servlet、HTTP 或数据库连接。各层辅助代码留在本层。

## API

路径相对于 `/course-system`；JSON 固定包含 `code`、`message`、`data`，响应使用 UTF-8 并设置 `Cache-Control: no-store`。

| 请求 | 请求内容 | 成功 | 失败 |
| --- | --- | --- | --- |
| POST `/api/login` | application/x-www-form-urlencoded；studentId、password 各一次，无查询字符串 | 200 / SUCCESS，data 为 studentId、studentName | 400 / INVALID_PARAMETER；401 / INVALID_CREDENTIALS；500 / INTERNAL_ERROR |
| GET `/api/courses` | 浏览器自动携带 JSESSIONID Cookie | 200 / SUCCESS，data 为课程数组；无课程时 [] | 401 / UNAUTHORIZED；500 / INTERNAL_ERROR |

登录字段按原字符串精确匹配；不去空格或转换大小写。登录成功使旧 Session 失效并创建新会话，保存 String 类型 studentId，30 分钟无活动超时。失败或登录内部异常使已有会话失效。前端不保存密码或会话标识到浏览器存储、URL 或控制台；JSON 响应不包含密码。

## 验证与已知问题

具体执行结果见 [TEST-RESULTS.md](TEST-RESULTS.md)，区分已经执行的检查与需要人工复核的项目。测试不属于应用运行依赖，也没有用模拟数据替换 DAO。运行环境改变后应重新执行指南 T01–T15。

排查建议：500 通常需先检查数据库启动状态、专用账号权限和 Tomcat 进程环境变量；404 检查 WAR 名称与部署上下文；修改代码后重新 Maven 打包和部署。服务器日志只记录失败请求种类及异常类型，不输出凭证或会话 ID。

## 提交 GitHub

仓库根目录应直接包含本项目的 `pom.xml`、`README.md`、`db/`、`src/` 和下面四个独立 ZIP；不要再套一层 course-system 文件夹：

| ZIP | 唯一顶层目录 | 内容来源 |
| --- | --- | --- |
| view.zip | webapp/ | src/main/webapp/ |
| controller.zip | controller/ | src/main/java/edu/course/controller/ |
| service.zip | service/ | src/main/java/edu/course/service/ |
| dao.zip | dao/ | src/main/java/edu/course/dao/ |

四个 ZIP 必须与最终源码相同；修改对应层后需重新打包。各包只放本层源码及必要静态资源，不包含 model、pom.xml、db、README、编译产物或 IDE 配置。不把四个 ZIP 合并为总包。

不要上传 target、JDK、Tomcat、JAR 或实际数据库凭证；`.gitignore` 已提供。已附 [登录页](screenshots/login.png) 和 [课程页](screenshots/courses.png) 的实际运行截图，截图不展示 Cookie 或实际凭证。可使用 Git 或 GitHub 网页上传。最后向课程平台提交个人仓库 URL，授予教师访问权限，确认四个 ZIP 可分别下载。截止时间以教师通知为准。

本项目使用 AI 辅助生成与验证，提交者需阅读理解代码、在自己的环境复现运行，并按课程要求如实说明使用情况。请保留个人开发和修改记录。
