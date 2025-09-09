# Ant Design Pro

This project is initialized with [Ant Design Pro](https://pro.ant.design). Follow is the quick guide for how to use.

## Environment Prepare

Install `node_modules`:

```bash
npm install
```

or

```bash
## 前端部署步骤（中文）

### 环境要求
- Node.js 16 及以上
- 推荐使用 pnpm 或 npm

### 部署流程
1. 安装依赖
	```bash
	pnpm install
	# 或
	npm install
	```
2. 配置环境变量（如有 .env 文件需求，可参考 .env.example）
	```bash
	cp .env.example .env
	# 根据实际情况修改 .env
	```
3. 启动开发服务器
	```bash
	pnpm dev
	# 或
	npm run dev
	```
4. 构建生产环境
	```bash
	pnpm build
	# 或
	npm run build
	```
5. 部署 dist 目录到 Web 服务器（如 Nginx、静态托管平台等）

### 常见问题
- 如遇端口冲突或 API 代理问题，请检查 config/proxy.ts 配置。
- 推荐使用现代浏览器访问。
yarn
```

## Provided Scripts

Ant Design Pro provides some useful script to help you quick start and build with web project, code style check and test.

Scripts provided in `package.json`. It's safe to modify or add additional script:

### Start project

```bash
npm start
```

### Build project

```bash
npm run build
```

### Check code style

```bash
npm run lint
```

You can also use script to auto fix some lint error:

```bash
npm run lint:fix
```

### Test code

```bash
npm test
```

## More

You can view full document on our [official website](https://pro.ant.design). And welcome any feedback in our [github](https://github.com/ant-design/ant-design-pro).
