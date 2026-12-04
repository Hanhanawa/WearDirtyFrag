# 仓库协作约定

本文件适用于整个仓库。面向使用者的介绍与构建步骤见 `README.md`。

## 项目概况

- 项目名称为 `WearDirtyFrag`，应用包名与命名空间为 `cc.star0.wear.dirtyfrag`。
- 主要适配 `armv8l` 系统，重点设备为小米手表 5 系列（设备代号：`grass`、`grasslte`）。
- 这是面向 Wear OS 的实验性应用，涉及原生程序与内核模块。不要把构建成功、KMI 匹配或资源清单命中等同于设备上运行成功。
- 界面使用 Kotlin、Jetpack Compose 与 Wear Compose Material 3；部分业务和独立测试使用 Java；原生部分使用 C、汇编、CMake 与 Kbuild。

## 目录与事实来源

- `app/src/main/java/cc/star0/wear/dirtyfrag/`：界面、状态、服务、开机接收器与运行日志。
- `app/src/main/res/`：字符串、主题、图标及其他 Android 资源。
- `app/src/main/jniLibs/`：原生源码、辅助程序与内嵌模块声明；不要仅根据目录名将其视为预编译 JNI 库。
- `lkm/`：内核模块源码与构建规则。
- `tests/`：主机侧 C 模块选择测试与 Java 内核支持分类测试。
- `.github/workflows/build.yml`：CI 的模块矩阵、构建、测试和发布流程。
- Android SDK、ABI、签名和压缩配置以 `app/build.gradle.kts` 为准；依赖版本同时检查根构建脚本和 `gradle/libs.versions.toml`。

## 修改边界

- 修改前检查工作区状态和相关源码，保留已有未提交内容。不要为了本次任务顺便重构或升级依赖。
- 保持现有 Kotlin、Java、C 与 XML 风格；新依赖通过版本目录声明，并只添加实际需要的依赖。
- 不要擅自更改应用包名、Manifest 组件名、偏好设置文件名或键名、进程名和 IPC 消息约定。
- 涉及开机配置时，同时检查 `MainActivity.kt`、`BootReceiver.java` 及设备保护存储中的偏好设置，避免破坏解锁前启动逻辑或失败保护。
- 不要删除 `app/proguard-rules.pro` 或移除构建脚本对它的引用。保留现有 native 方法规则；未经明确要求，不关闭 release 的代码压缩、混淆或资源压缩。
- 不修改与任务无关的原生运行逻辑、系统文件路径、内核模块行为或安全检查。

## 界面与资源

- 沿用 Wear Compose Material 3、现有滚动与导航结构，兼顾圆形屏幕的边缘裁切和可点击区域。
- 用户可见文案使用字符串资源，并同步维护 `values/strings.xml` 和 `values-zh-rCN/strings.xml` 中的对应键。
- 内核清单位于 `app/src/main/res/values/supported_kernels.xml`，使用不可翻译的 `string-array`，通过 `R.array.supported_kernels` 读取；不要恢复为逐行读取的 raw 文本资源。
- 保留系统 SplashScreen 方案：`MainActivity.onCreate()` 在 `super.onCreate()` 前调用 `installSplashScreen()`；启动主题使用黑色背景、48dp 圆形图标，并通过 `postSplashScreenTheme` 返回常规主题。
- 不增加独立的 Splash Activity，也不为展示启动页添加固定等待时间。

## 内核支持一致性

- 调整 KMI 矩阵时，联动检查以下文件，避免应用分类、模块选择和实际打包内容不一致：
  - `app/src/main/java/cc/star0/wear/dirtyfrag/KernelSupport.java`
  - `app/src/main/jniLibs/ko_select.h`
  - `app/src/main/jniLibs/CMakeLists.txt` 及声明模块符号的汇编文件
  - `Makefile` 与 `.github/workflows/build.yml`
  - `tests/KernelSupportTest.java` 与 `tests/ko_select_test.c`
- 维护清单时保留完整内核身份信息，并确认测试预期是否需要同步更新。不要把未实际验证的设备描述为已经兼容。
- 不要使用空文件或伪造 `.ko` 文件来绕过构建依赖或测试。

## 验证与交付

- 使用仓库自带的 Gradle Wrapper，不依赖系统 Gradle。CI 使用 JDK 21；Java 源码兼容级别为 11，两者不要混淆。
- 主机侧测试命令见 `README.md`。C 测试不需要 Android 设备；Java 测试需要真实的八个模块文件；APK 构建还需要 Android SDK、NDK 和 CMake。
- 修改 Kotlin、Manifest、资源或依赖后，在环境允许时运行 `./gradlew :app:assembleDebug`；涉及 R8 时还应验证配置好签名的 release 构建。
- 无法构建时，完成可执行的静态检查，并明确说明缺少的环境。不要把 XML 解析成功说成 AAPT2 链接、R8 优化或真机验证成功。
- 未经用户明确同意，不安装应用到设备、不触发提权、不启用开机自启、不加载模块、不重启设备。
- 不提交密钥、密码、`local.properties`、构建产物、生成的 `.ko`、辅助二进制或包含设备敏感信息的日志。
- 不自动提交、推送或创建发布标签。交付时简要列出修改、已运行检查和未验证事项。
