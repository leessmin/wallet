# 我的钱包

一个使用 Kotlin 和 Jetpack Compose 开发的 Android 个人钱包应用。按发薪日设置预算周期，每天记录剩余余额，应用据此估算当日支出，并提供日报、周报、月报和年报。

> **纯 Vibe Coding 项目**：从需求描述开始，通过自然语言与 AI 协作完成界面、功能和代码迭代。项目会继续根据实际使用反馈调整。

## 功能

- **预算周期**：设置每月周期开始日和周期预算，默认每月 15 日、预算 ¥2,000。
- **每日余额**：输入当天还剩的钱，应用根据前一条余额记录计算净支出。
- **周期概览**：显示周期剩余金额、剩余天数和平均每日建议额度。
- **收支报表**：按日、周、月、年查看净支出和余额记录，可选择日期或切换统计区间。
- **独立通知**：分别设置“今日余额通知”和“更新余额通知”的开关及提醒时间。
- **JSON 数据备份**：选择文件夹或云端文件提供方导出数据；导入有效备份时会覆盖当前余额记录和所有设置。
- **本地保存**：每日余额使用 Room 保存到 SQLite；预算周期和提醒设置使用 SharedPreferences 保存。
- **浅蓝主题**：采用浅蓝色界面配色和钱包应用图标。

### 支出计算

当天净支出按“同一预算周期内最近一条更早的余额 − 当天剩余余额”计算；周期首日以周期预算作为上一条余额。中间缺少某天的记录时，仍使用最近一条余额计算。余额增加时会显示为负的净支出。

## 技术栈

- Kotlin、Jetpack Compose、Material 3
- AndroidX Lifecycle、ViewModel、StateFlow
- Room、SQLite、KSP
- AlarmManager、Android 通知渠道
- Gradle Kotlin DSL、版本目录

## 项目结构

```text
app/src/main/java/com/leessmin/wallet/
├── data/
│   ├── local/          # Room Entity、DAO、Database
│   ├── reminder/       # 通知类型与闹钟调度
│   └── repository/     # 钱包数据与设置仓库
├── di/                 # AppContainer 与依赖组装
├── ui/
│   ├── screens/        # 钱包、报表、设置页面
│   ├── theme/          # Compose 主题和颜色
│   ├── WalletApp.kt
│   ├── WalletUiState.kt
│   └── WalletViewModel.kt
├── MainActivity.kt
├── ReminderReceiver.kt
└── WalletApplication.kt
```

## 构建与运行

需要安装 JDK 17 或更新版本，以及 Android SDK 37。项目当前 `minSdk` 为 34。

```bash
./gradlew assembleDebug
```

生成的 APK 通常位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

在 Android Studio 中打开项目后，也可以选择 `app` 配置直接运行到设备或模拟器。

## 通知说明

Android 13 及以上系统需要授予通知权限。提醒由 Android 闹钟服务调度，实际触发时间可能受系统省电策略影响；通知渠道也需要在系统设置中保持开启。
