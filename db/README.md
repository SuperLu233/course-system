# 实验数据库配置

## 版本和驱动

- MySQL Community Server 8.4.7（独立进程，已用于本项目验证）。
- Maven 驱动：`com.mysql:mysql-connector-j:8.3.0`，已在根目录 `pom.xml` 声明，由 Maven 打包进 WAR。
- MySQL 官方下载：<https://dev.mysql.com/downloads/mysql/>。

## 安装、启动与初始化

1. 安装 MySQL 8.4，使用安装配置工具设置管理员密码、端口和服务。启动该 MySQL 服务；Windows 可在“服务”中启动安装时设置的服务名。数据库必须在 Tomcat 以外独立运行。
2. 用管理员账号连接自己的实验数据库服务（下面示例端口为 3306）：

   ```powershell
   mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root -p
   ```

3. 在 mysql 命令行执行初始化脚本，路径改成自己的文件位置，建议使用正斜杠：

   ```sql
   SOURCE C:/你的项目路径/course-system/db/init.sql;
   ```

   脚本先创建专用库和两张表，再重置两张实验表的数据。**重复执行会删除并重新写入 `course_system.students` 和 `course_system.courses` 的数据；只能在本实验专用库执行。** 不删除其他数据库。若已有不同表结构，请先备份并另行建立本实验专用环境。

4. 使用管理员账号为应用创建仅能查询实验数据的专用账号。下列密码只是占位符，执行前替换；不要将实际密码写进仓库：

   ```sql
   CREATE USER 'course_app'@'127.0.0.1' IDENTIFIED BY '替换为你的实验数据库密码';
   GRANT SELECT ON course_system.* TO 'course_app'@'127.0.0.1';
   ```

   若账号已存在，由管理员确认权限并自行调整密码，不必重复创建。客户端地址或服务器部署方式不同，请相应调整账号 host。

## 让 Tomcat 取得连接配置

在启动 Tomcat 的同一个 PowerShell 窗口中设置：

```powershell
$env:COURSE_DB_URL = 'jdbc:mysql://127.0.0.1:3306/course_system?characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&sslMode=DISABLED&allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=10000'
$env:COURSE_DB_USER = 'course_app'
$env:COURSE_DB_PASSWORD = '替换为你的实验数据库密码'
$env:JAVA_HOME = 'C:\你的JDK17路径'
& 'C:\你的Tomcat路径\bin\catalina.bat' run
```

上面的连接参数用于本机实验服务；远程数据库请按服务端要求配置 TLS。不要提交含实际凭证的 URL、脚本、截图或日志。可以使用 PowerShell 的 `Read-Host -MaskInput`（PowerShell 7）输入密码，避免明文写进命令历史。

使用 IDE 启动时，在该 Tomcat 运行配置的“环境变量”处填入上述三个 `COURSE_DB_*` 变量；不要仅设置到 Maven 运行配置。使用 Windows 服务启动时，需要为服务进程配置环境，而当前终端变量不会传入已经运行的服务。变量修改后重启对应 Tomcat/IDE 进程。

## 连接测试

先从命令行确认专用账号可以查询：

```powershell
mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u course_app -p course_system
```

```sql
SELECT student_id, student_name FROM students ORDER BY student_id;
SELECT * FROM courses ORDER BY course_id;
```

应有两个学生、四门课程（包括 remaining 为 0 的 CS003）。随后部署 Web 应用，用 `20260001 / demo123` 登录，应显示三门可选课程。

T14、T15 自测涉及更新或停止自己的实验数据库，使用有权限的管理账号执行；Web 应用专用账号只需 SELECT。结束后恢复 CS003.remaining 为 0、其余课程原始名额以及正常数据库连接。
