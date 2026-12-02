# Chest Cavity EMI

> 本项目由 gpt-5.6-sol 辅助开发。

Chest Cavity 的 EMI / JEI 客户端集成，适用于 Forge 1.20.1。

## 功能

- 在 EMI 与 JEI 中提供 Chest Cavity 胸腔类型页面：器官槽位、开胸器、可翻页的生物列表。
- 使用真实的客户端实体模型渲染预览；配方槽位跟随鼠标，搜索列表使用固定视角头像。
- 生物可作为成分检索，支持中文名称与 `namespace:id`，提供 16px 头像。
- 运行时动态读取 Chest Cavity 的类型与实体分配，不硬编码器官、实体或类型名。
- 同时安装 JEI 与 EMI 时，EMI 通过 JEI 插件桥接复用同一套分类；任一查看器缺失时模组仍可加载。

## 环境要求

| 组件 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.4.22 或更高 |
| Chest Cavity | 2.17.1 或更高 |
| BooneForgeAPI | 1.2 |
| JEI | 15.49 或更高（可选） |
| EMI | 1.1.24 或更高（可选） |

至少安装 JEI 或 EMI 之一，才能浏览胸腔类型分类。

## 构建

第三方模组 jar 不随仓库分发，请将以下文件放入 `libs/`：

- `jei-1.20.1-forge-15.49.0.187.jar`
- `emi-1.1.24+1.20.1+forge.jar`
- `chestcavity-1.20.1-2.17.1.1.jar`（文件名可带整合包前缀，构建按后缀匹配）
- `booneforgeapi-1.20.1-1.2.jar`

```text
gradlew.bat build --no-daemon
```

也可以使用 `-PmodsDir=<路径>` 指向现有的 `mods` 目录。产物位于 `build/libs/chestcavity_emi-forge-1.20.1-1.1.0.jar`。

## 许可证

MIT，见 [LICENSE](LICENSE)。

## 致谢

- gpt-5.6-sol — 辅助代码与文档。
- Chest Cavity 作者 David Troyer 与 BoonelDanForever — 本模组集成的对象。
