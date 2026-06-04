# FileManager Pro

企业内部统一的文件存储与管理中心，覆盖文件上传下载、回收站、导入导出任务、PowerJob任务记录、AI辅助描述和分类建议。当前版本是可运行MVP，适合本地演示和部署到已有云服务器 Docker 环境。

## 默认账号

- 管理员：`admin / admin123`
- 普通用户：`user / user123`

## 本地启动

后端默认使用 H2 文件数据库和 `./data/files` 本地目录，适合快速演示：

```bash
cd backend
mvn "-Dmaven.test.skip=true" package
mvn spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run build
npm run dev
```

访问 `http://localhost:5173`，前端会代理 `/api` 到 `http://localhost:8080`。

本项目已内置本地缓存配置：

- Maven：`backend/.mvn/maven.config` 将依赖缓存放到项目根目录 `.m2repo`
- npm：`frontend/.npmrc` 将缓存放到 `frontend/.npm-cache`

这样可以避免 Windows 用户目录或全局 Maven 仓库权限导致的构建失败。

## 本地验证命令

```bash
cd backend
mvn "-Dmaven.test.skip=true" package
java -jar target/filemanager-pro-0.1.0.jar
```

另开终端验证登录：

```bash
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

前端验证：

```bash
cd frontend
npm install
npm run build
npm run dev
```

也可以使用 MySQL/Redis 版本：

```bash
cd deploy
docker compose -f docker-compose.local.yml up -d --build
```

## 云服务器部署

你的云服务器已部署 Nacos、MySQL 8、PowerJob、Redis 时，只需要部署本项目后端和前端容器，并通过环境变量连接这些服务。参考 `deploy/.env.example`：

```bash
docker build -t filemanager-pro-backend:0.1.0 backend
docker run -d --name filemanager-backend --env-file deploy/.env.example \
  -p 8080:8080 -v /data/filemanager:/data/filemanager filemanager-pro-backend:0.1.0

docker build -t filemanager-pro-frontend:0.1.0 frontend
docker run -d --name filemanager-frontend -p 80:80 filemanager-pro-frontend:0.1.0
```

服务器文件存储路径默认：

- 文件目录：`/data/filemanager/files`
- 临时目录：`/data/filemanager/temp`

请提前创建目录并确保容器有读写权限。

## Nacos配置

示例见 `deploy/nacos-config-example.yml`。推荐：

- namespace：`filemanager`
- data_id：`filemanager-pro.yml`
- group：`DEFAULT_GROUP`

MVP当前优先读取环境变量和 `application.yml`。接入 Spring Cloud Alibaba Nacos Config 后，可直接复用示例配置。

## PowerJob说明

MVP提供 `PowerJobHandlers` 作为4个处理器示例：

- `cleanupTempFiles`
- `cleanupExpiredLinks`
- `dailyStatistics`
- `diskCapacityCheck`

当前也提供 `/api/jobs/trigger?name=daily-stat` 和 `/api/jobs/trigger?name=disk-check` 方便演示。接入真实PowerJob worker starter后，在对应方法上添加PowerJob注解，并在PowerJob控制台注册应用 `filemanager-pro`。

## AI集成

AI默认关闭：`AI_ENABLED=false`。开启后可调用：

- 文件AI描述：`/api/ai/files/{fileId}/description`
- 文件分类建议：`/api/ai/files/{fileId}/suggest`
- AI问答：`/api/ai/ask`

OCR仅预留字段 `file_ext_attr` 和接口扩展空间，当前未接入真实视觉模型。

## 演示流程

运营人员登录后上传Excel或文档，在文件管理页点击“AI描述”或“分类建议”，再发起导入/导出任务，查看仪表盘、操作日志和定时任务记录。管理员还可以查看用户、存储配置和AI配置页面。

## K8s

`deploy/k8s-deployment.yaml` 包含 Deployment、Service、ConfigMap、PVC 示例：

```bash
kubectl apply -f deploy/k8s-deployment.yaml
```
