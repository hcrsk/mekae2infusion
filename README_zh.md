# Mek AE2 Infusion

[![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green)](https://www.minecraft.net/)
[![Forge](https://img.shields.io/badge/Forge-47.4.10-blue)](https://minecraftforge.net/)
[![Mekanism](https://img.shields.io/badge/Mekanism-10.4.x-purple)](https://github.com/mekanism/Mekanism)
[![AE2](https://img.shields.io/badge/AE2-15.x-orange)](https://github.com/AppliedEnergistics/Applied-Energistics-2)

**独立的 Forge 1.20.1 附属模组**，用于桥接 [Mekanism](https://github.com/mekanism/Mekanism) 和 [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) 的注入系统。

## 📋 概述

本模组提供一个 **注入转换器 (Infusion Converter)** 方块，可将物品转换为 Mekanism 注入类型 (InfuseType)，并支持 AE2 网络集成。它使用 AE2 的样板提供器 (Pattern Provider) 和 Applied Mekanistics 实现自动化注入管道。

### 核心功能

- **注入转换器**: 将物品转换为 Mekanism 注入类型
- **AE2 集成**: 支持样板提供器实现自动合成
- **Mekanism GUI**: 完整的 Mekanism 风格界面，包含能量条和进度指示器
- **JEI 支持**: 注册为 `INFUSION_CONVERSION` 配方催化剂
- **可升级**: 支持速度和能量升级

## 🔧 依赖要求

| 模组 | 版本 | 必需 | 说明 |
|-----|---------|----------|-------|
| [Minecraft](https://www.minecraft.net/) | 1.20.1 | ✅ | 基础游戏 |
| [Forge](https://minecraftforge.net/) | 47.4.10 | ✅ | 模组加载器 |
| [Mekanism](https://github.com/mekanism/Mekanism) | 10.4.15.75 | ✅ | 核心依赖 |
| [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) | 15.4.9 | ✅ | 网络集成 |
| [Applied Mekanistics](https://github.com/AppliedEnergistics/Applied-Mekanistics) | 1.4.2 | 可选 | AE2-Mekanism 桥接 |
| [JEI](https://github.com/mezz/JustEnoughItems) | 15.2.0.27 | 可选 | 配方查看 |

### 版本兼容性

上表列出构建和测试基准。声明的版本范围为 Mekanism `[10.4,10.5)`、
AE2 `[15,16)`，并不保证所有已发布版本的任意组合均兼容。

- 最终 JAR 在选定的 157 种服务端配置中通过 **154 种**（原 V5.4 为 153 种），
  修复了 Mekanism 10.4.7.42 的注册 API 不兼容。其余 3 种未通过情况见下文。
- AE2 15.2.14 即使不安装本附属模组也会发生启动/mixin 错误；
  AE2 15.2.15 的发布说明确认修复了其构建问题。
- AE2 15.0.0-alpha 低于本模组未更改的 `[15,16)` 下限。
  AE2 15.0.5-beta 要求 Forge `[47.0.1,47.1.3]`，与测试基准
  Forge 47.4.10+ 不兼容。预发布版本不会自动获得支持。
- 必须安装 AE2 自身要求的依赖：AE2 15.4.9 要求 GuideME
  `[20.1.7,20.2.0)`，矩阵使用 20.1.13。
- 测试覆盖选定的端点及单个依赖版本扫描，并非全部组合。
  服务端测试未验证客户端 JEI/GUI/渲染及完整合成 CPU 流程。

详见[兼容性证据与限制](docs/compatibility-investigation.md)（英文），包含精确异常、
依赖要求、原始版本/无附属模组对照实验和 CI 链接。

> ⚠️ **注意**: Mekanism 10.5.x 适用于 Minecraft 1.20.4 (NeoForge)，10.6.x 适用于 Minecraft 1.21 (NeoForge)。本模组仅支持 Minecraft 1.20.1。

## 🚀 安装说明

### 前置要求

1. Minecraft Java Edition 1.20.1
2. Forge 47.4.10 或更高版本
3. Mekanism 10.4.x
4. Applied Energistics 2 15.x

### 安装步骤

1. **下载** 最新版本：[Releases](https://github.com/yourusername/mekae2infusion/releases)
2. **安装** Forge 1.20.1（如果尚未安装）
3. **放置** 模组 JAR 文件到 `mods/` 文件夹
4. **安装** 必需依赖（Mekanism、AE2）
5. **启动** Minecraft 并选择 Forge 配置文件

### 模组包集成

本模组专为模组包设计。建议与以下模组一起使用：
- Mekanism（必需）
- Applied Energistics 2（必需）
- Applied Mekanistics（推荐，用于完整的 AE2-Mekanism 集成）

## 🎮 功能特性

### 注入转换器

本模组的核心方块，将物品转换为 Mekanism 注入类型。

**合成配方**:
```
AQA
ROR
IFI
```
其中：
- A = 注入合金 (Infused Alloy)
- Q = 赛特斯石英水晶 (Certus Quartz Crystal)
- R = 红石 (Redstone)
- O = 锇锭 (Osmium Ingot)
- I = 铁锭 (Iron Ingot)
- F = 冶金注入器 (Metallurgic Infuser)

**技术参数**:
- **能量消耗**: 64 FE/tick 基础值（速度升级可减少）
- **处理时间**: 5 秒基础值（速度升级可减少）
- **储罐容量**: 10,000 mB（注入类型）
- **能量容量**: 20,000 FE（能量升级可增加）

**支持升级**:
- 速度升级：减少处理时间
- 能量升级：增加能量容量

### GUI 界面

完整的 Mekanism 风格图形用户界面，包含：
- 实时能量条显示
- 处理进度条
- 注入类型指示器
- 输入/输出槽位
- 能量槽位
- 错误警告指示器

### JEI 集成

- 注册为 `INFUSION_CONVERSION` 配方催化剂
- 显示所有可用的注入转换配方
- 显示能量需求和处理时间

## 🔌 AE2 集成

### 样板提供器支持

注入转换器与 AE2 的样板提供器配合使用，实现自动化合成：

1. **创建样板**: 编码物品到注入转换的样板
2. **连接网络**: 将样板提供器放置在注入转换器旁边
3. **自动化**: AE2 将根据需要自动请求转换

### Applied Mekanistics

实现完整的 AE2-Mekanism 集成：
- 将注入类型导出到 AE2 网络
- 从 AE2 网络导入物品进行转换
- 自动化注入管道

## ⚙️ 配置选项

### 侧面配置

注入转换器支持 Mekanism 的侧面配置系统：
- **输入面**: 物品（可配置）
- **输出面**: 注入类型（可配置）
- **能量面**: 能量（可配置）

### 自动输出

集成弹射器组件，可自动将注入类型输出到相邻方块。

## 🛠️ 开发信息

### 从源码构建

```bash
# 克隆仓库
git clone https://github.com/yourusername/mekae2infusion.git
cd mekae2infusion

# 使用 Gradle 构建
./gradlew build

# 运行客户端进行测试
./gradlew runClient
```

### 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/moyan/mekae2infusion/
│   │       ├── client/           # 客户端代码
│   │       │   ├── gui/          # GUI 屏幕
│   │       │   └── jei/          # JEI 集成
│   │       ├── common/           # 通用代码
│   │       ├── content/          # 游戏内容
│   │       │   └── converter/    # 注入转换器
│   │       └── registry/         # 注册系统
│   └── resources/
│       ├── assets/               # 纹理、模型、语言文件
│       ├── data/                 # 配方、战利品表
│       └── META-INF/             # 模组元数据
```

### 核心类

- `InfusionConverterBlockEntity`: 核心方块实体逻辑
- `InfusionConverterScreen`: GUI 实现
- `BridgeJeiPlugin`: JEI 集成
- `ModBlocks`: 方块注册
- `ModBlockEntityTypes`: 方块实体注册

## 🐛 已知问题

### JEI 插件加载失败

**问题**: JEI 插件可能加载失败，显示 `IllegalStateException: JEI is not loaded`

**原因**: Mekanism 10.4.0+ API 变更，`IMekanismAccess.INSTANCE.jeiHelper()` 的调用方式改变

**解决方案**:
1. 使用化学品罐 + 右键点击过滤槽
2. 使用仪表滴管提取化学品
3. 使用鼠标滚轮点击化学品条目

### 化学品样板编码

**问题**: 无法从 JEI 拖拽化学品到 AE2 样板终端

**解决方案**:
1. 使用仪表滴管方法
2. 使用化学品罐右键点击
3. 使用鼠标滚轮点击化学品条目

### NBT 物品自动合成

**问题**: 带有能量/配置 NBT 的 Mekanism 物品可能在 AE2 自动合成中失败

**解决方案**: 始终使用全新（未合成）的物品进行样板编码

## 📚 API 使用

### 开发者指南

如果你正在开发附属模组或集成：

```java
// 检查 Mekanism 是否已加载
if (ModList.get().isLoaded("mekanism")) {
    // 访问 Mekanism API
    IMekanismAccess access = IMekanismAccess.INSTANCE;
}

// 安全访问 JEI 帮助器
try {
    var jeiHelper = IMekanismAccess.INSTANCE.jeiHelper();
} catch (IllegalStateException e) {
    // JEI 未加载
}
```

### 配方类型

- `MekanismRecipeType.INFUSION_CONVERSION`: 主要配方类型
- `ItemStackToInfuseTypeRecipe`: 转换配方类

## 🤝 贡献指南

欢迎贡献！请：

1. Fork 仓库
2. 创建功能分支
3. 进行修改
4. 添加测试（如果适用）
5. 提交拉取请求

### 开发环境设置

1. 克隆仓库
2. 导入到 IDE（推荐 IntelliJ IDEA）
3. 运行 `./gradlew genIntellijRuns` 配置 IDE
4. 使用 `./gradlew runClient` 进行测试

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE.txt](LICENSE.txt) 文件。

## 🙏 致谢

- **Mekanism 团队**: 提供了优秀的科技模组
- **Applied Energistics 团队**: 提供了网络系统
- **Forge 团队**: 提供了模组开发平台
- **社区**: 提供反馈和测试

## 📞 支持

- **问题反馈**: [GitHub Issues](https://github.com/yourusername/mekae2infusion/issues)
- **讨论交流**: [GitHub Discussions](https://github.com/yourusername/mekae2infusion/discussions)
- **维基文档**: [GitHub Wiki](https://github.com/yourusername/mekae2infusion/wiki)

## 🔗 相关链接

- [Mekanism GitHub](https://github.com/mekanism/Mekanism)
- [Applied Energistics 2 GitHub](https://github.com/AppliedEnergistics/Applied-Energistics-2)
- [Applied Mekanistics GitHub](https://github.com/AppliedEnergistics/Applied-Mekanistics)
- [Forge 官网](https://minecraftforge.net/)
- [Minecraft 论坛](https://www.minecraftforum.net/)

---

**注意**: 本模组与 Mekanism 或 Applied Energistics 2 团队无关。它是为社区使用而创建的独立附属模组。