# SubVault 使用指南

## 环境要求

| 依赖 | 版本 |
|------|------|
| Node.js | 18+ |
| JDK | 17+ |
| Maven | 3.9+（项目自带，可选） |

---

## 一、本地开发

前后端分开运行，前端通过 Vite 代理把 `/api` 请求转发到后端。

### 1. 启动后端（Spring Boot，端口 8080）

```bash
cd subtitle-finder-backend

# Windows
set JAVA_HOME=D:\jdk
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

启动后访问 http://localhost:8080/api/movies 验证。

### 2. 启动前端（Vite，端口 5173）

```bash
cd subtitle-finder
npm install
npm run dev
```

浏览器自动打开 http://localhost:5173。

前端请求 `/api/*` 会被 Vite 自动转发到 `http://localhost:8080`，无需手动配置。

---

## 二、生产构建（单一 JAR 包）

把前端打包放入后端，生成一个包含所有静态资源的可执行 JAR。

### Windows

```bash
build.bat
```

### macOS / Linux

```bash
cd subtitle-finder-backend
bash build.sh
```

构建成功后运行：

```bash
java -jar subtitle-finder-backend/target/subtitle-finder-backend-1.0.0.jar
```

打开 http://localhost:8080 即可访问完整站点（前端页面 + API 都在同一端口）。

### 自定义端口

```bash
java -jar subtitle-finder-backend/target/subtitle-finder-backend-1.0.0.jar --server.port=9090
```

---

## 三、部署到香港服务器（推荐）

香港服务器直接访问 TMDB 和 OpenSubtitles API，**不走代理**，彻底解决代理被 Cloudflare 拦截的问题。

### 服务器推荐

| 供应商 | 产品 | 价格 | 说明 |
|--------|------|------|------|
| **腾讯云** | 轻量应用服务器（香港） | ￥24/月起 | 国内用户首选，延迟低 |
| **阿里云** | 轻量应用服务器（香港） | ￥24/月起 | 跟腾讯云差不多 |
| **Vultr** | Cloud Compute（新加坡） | $6/月 | 可选 HK/SG，国际线路 |
| **雨云** | 香港轻量 | 非常便宜 | 适合练手，稳定性一般 |
| **Zeabur** | PaaS | 有免费额度 | 不用管服务器，直接部署 |

> **新手推荐**：腾讯云轻量，性价比高，可以直接搜"腾讯云轻量应用服务器 香港"，24块钱一个月。经常有新用户优惠，第一年可能只要几十块。

---

### 第一步：服务器初始化

买好服务器后 SSH 登录（用户名一般是 `root`）：

```bash
ssh root@你的服务器IP
```

> 腾讯云/阿里云的控制台提供了网页版终端，也可以直接在浏览器里操作。

先装环境：

```bash
# 1. 更新系统
apt update && apt upgrade -y

# 2. 安装 Java 17
apt install -y openjdk-17-jdk

# 3. 验证安装
java -version
# 应该输出 openjdk version "17.x.x"
```

---

### 第二步：本机构建 JAR 包

在你本机（D:\vibecoding\folder）先打好包。

**Windows**（双击或在终端运行）：

```bash
build.bat
```

或者手动两步走：

```bash
# 1. 构建前端
cd /d D:\vibecoding\folder\subtitle-finder
npm run build

# 2. 复制前端到后端
xcopy /e /y dist\* "D:\vibecoding\folder\subtitle-finder-backend\src\main\resources\static\"

# 3. 构建后端 JAR
cd /d D:\vibecoding\folder\subtitle-finder-backend
set JAVA_HOME=D:\jdk
set PATH=D:\vibecoding\folder\subtitle-finder-backend\maven-dist\apache-maven-3.9.6\bin;%JAVA_HOME%\bin;%PATH%
mvn package -DskipTests
```

构建完成后 JAR 在：
```
D:\vibecoding\folder\subtitle-finder-backend\target\subtitle-finder-backend-1.0.0.jar
```

---

### 第三步：上传 JAR 到服务器

在**本机**开终端，把 JAR 传上去：

```bash
scp D:\vibecoding\folder\subtitle-finder-backend\target\subtitle-finder-backend-1.0.0.jar root@你的服务器IP:/opt/
```

> 如果用的是轻量应用服务器，腾讯云/阿里云控制台有文件上传功能，可以直接上传。

---

### 第四步：创建应用配置

在**服务器**上创建生产环境配置文件，永久关闭代理：

```bash
tee /opt/application-prod.yml << 'EOF'
server:
  port: 8080

tmdb:
  api-key: ${TMDB_API_KEY:bf1869747c820f624421a0a3108f514d}
  base-url: https://api.themoviedb.org/3
  image-base-url: https://image.tmdb.org/t/p
  proxy:
    host: ""
    port: 0

opensubtitles:
  api-key: ${OS_API_KEY:aENNyvgxFZwWZ3HEXVSudKZzdaf336KQ}
  base-url: https://api.opensubtitles.com/api/v1

logging:
  level:
    com.subvault: INFO
EOF
```

> `proxy.host: ""` 表示代理关闭。香港不墙，TMDB 和 OpenSubtitles 直连即可。

---

### 第五步：注册系统服务（systemd）

让应用开机自启、崩溃自动重启：

```bash
tee /etc/systemd/system/subvault.service << 'EOF'
[Unit]
Description=SubVault
After=network.target

[Service]
WorkingDirectory=/opt
ExecStart=/usr/bin/java -jar /opt/subtitle-finder-backend-1.0.0.jar --spring.profiles.active=prod
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

# 启动服务
systemctl daemon-reload
systemctl enable --now subvault

# 查看状态
systemctl status subvault
```

看到 `active (running)` 就说明跑起来了。

---

### 第六步：开放防火墙

```bash
# 如果你用的轻量应用服务器，去控制台放行 8080 端口
# 如果是自己装的 ufw：
ufw allow 8080/tcp
```

现在浏览器访问 `http://你的服务器IP:8080`，应该能看到网站了。

---

### 第七步：配置 Nginx + 域名（可选但推荐）

```bash
# 安装 Nginx
apt install -y nginx

# 创建站点配置
tee /etc/nginx/sites-available/subvault << 'EOF'
server {
    listen 80;
    server_name 你的域名.com;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
EOF

# 启用站点
ln -s /etc/nginx/sites-available/subvault /etc/nginx/sites-enabled/
rm -f /etc/nginx/sites-enabled/default
nginx -t
systemctl reload nginx
```

然后去你的域名 DNS 里加一条 A 记录指向服务器 IP，就可以用域名访问了。

---

### 常用维护命令

```bash
# 查看应用日志
journalctl -u subvault -f

# 重启应用
systemctl restart subvault

# 更新 JAR 后重启
# 1. 上传新 JAR 到 /opt/
# 2. systemctl restart subvault

# 查看最近 50 行日志
journalctl -u subvault -n 50 --no-pager
```

---

## 四、API 端点一览

| 请求 | 说明 |
|------|------|
| `GET /api/movies` | 搜索电影，参数 `query`, `languages`, `types`, `page` |
| `GET /api/movies/{id}` | 电影详情，参数 `type`（movie/tv） |
| `GET /api/movies/{id}/subtitles` | 获取可下载字幕列表 |
| `GET /api/subtitles/download/{fileId}` | 下载字幕文件（.srt） |

---

## 五、目录结构

```
subtitle-finder/          # React 前端（Vite + TypeScript + Tailwind）
subtitle-finder-backend/  # Spring Boot 后端（Java 17）
  src/main/resources/
    application.yml       # 配置文件（TMDB、代理、OpenSubtitles）
    static/               # 构建后的前端文件（build 时自动生成）
subtitle-finder-back/     # 旧的静态文件副本（已废弃，可忽略）
```
