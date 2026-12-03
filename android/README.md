# 静签 Special Android 端源码

Special 版 Android 客户端，包名 `com.gduf.chuxiao.special`。手写构建，不依赖 Gradle / Android Studio。

> 底包是 **Special V2.5**。V3.0 加跨天返校守卫；V3.1 移除“未开窗先挂起”的签到等待；V3.2 修正守卫读取 `useTime` 的方式：逐条查 `getPassRecord`，不再把申报行当成实际扫码记录。

## 结构

```text
AndroidManifest.xml          应用清单（静签 Special / com.gduf.chuxiao.special）
build.ps1                    Windows 构建脚本
build.sh                     Git Bash 等价脚本
keystore.properties.example  签名配置模板（复制为 keystore.properties 后填自己的口令）
src/com/gduf/chuxiao/special/ 10 个 Special 源文件
libs/zxing-core-3.5.3.jar    ZXing（Apache-2.0）
res/                         主题、动画、图标资源
```

## 源文件

| 文件 | 作用 |
|---|---|
| `MainActivity.java` | Special 首页：去掉底部双主按钮与右上 `···`，新增关于作者、按课程分段的今日进度、完整注意事项与三状态 chip；V3 跨天返校守卫 |
| `SignActivity.java` | 底部「选择课程」sheet：勾选后直接批量提交，未到开窗时间也不排队等待；跳过已截止课程；成功回传首页绿色条 |
| `YgjClient.java` | 易广金接口层：登录、课表、当前课程、造码、提交、设备状态 |
| `PwdLoginActivity.java` | 易班账号密码登录（本地 RSA PKCS1 加密后调 `passport/login`） |
| `LoginWebActivity.java` | 网页登录兜底 |
| `ScanActivity.java` | 扫码（ZXing） |
| `QrGen.java` | 本地生成签到二维码 |
| `RootToken.java` | root 环境下一键读取本机 `loginToken` |
| `LogActivity.java` | 运行日志页 |
| `Logx.java` | 日志工具 |

## V3.1 签到修复

V3.0 的 `SignActivity` 在批量提交前有一段硬编码判断：只要当前时间早于开窗时间，就把课程放进 `pending`，启动 20 秒轮询，并提示“请保持本页打开”。这导致用户必须把 App 留在前台等到开窗。

V3.1 已删除 `pending`、`windowTick`、`startWindowTimer` / `stopWindowTimer` 及相关提示：

- 批量签到只检查“是否已签 / 是否已过截止”，其余课程立即提交；
- 未到开窗时间不再被拦截，也不会出现“等待 N”或“请保持本页打开”；
- 课程状态列只保留「待签 / 已截止 / 已签」；
- 与普通版 V7、iOS 的提交路径一致。

## 跨天返校守卫

- `doOverdue()` → `prepareSession()` → `checkReturnState()`；
- `checkReturnState()` 取最近最多 6 条 `getMyOutSchool` 申报，逐条调用 `getPassRecord` 查「出」「入」两个方向，按真实 `useTime` 取最新；
- 分为 `ON_CAMPUS` / `OUT_NORMAL` / `OUT_OVERDUE` / `UNKNOWN`；`ON_CAMPUS`、`OUT_NORMAL` 直接拦截；`OUT_OVERDUE` 弹原提交确认；`UNKNOWN` 弹二次确认；
- `runOverdue(String sid)` 使用已取得的 sid，不重复登录；
- `applyOverdueReturn()` 优先使用 save 返回的 `outSchoolID`，按当天 + `CXCS` / `outTypeName` 含「超时」选记录；
- `loadQRForRecordWithRetry()` 只查 `type=入`，失败等 1.5 秒重试一次。

## V3.2 与 V3.1 的差异

- `MainActivity.java`：新增 `passRecordForState()`；`checkReturnState()` 改为逐条查 `getPassRecord`，版本常量 `V3.2`；
- `PwdLoginActivity.java`：版本脚注 `V3.2`；
- `build.ps1` / `build.sh`：版本号 `V3.2 / 32`。

Special 界面布局、V3.1 的非窗口期直接签到不变。

## 构建

```powershell
cd android
pwsh ./build.ps1 -VersionName V3.2 -VersionCode 32
# 产物：build/aligned.apk（未签名）
```

需要 Android SDK（`build-tools`、`platforms/android-*`）与 JDK 11 以上。`build.ps1` 以脚本所在目录为工程目录，自动查找 SDK；也可用 `ANDROID_HOME` / `ANDROID_SDK_ROOT` 指定。

- 签名密钥库不入库；仓库只提供 `keystore.properties.example`。
- `build.ps1` 只产出 `build/aligned.apk`，签名单独用 `apksigner`。
- V3.2 与 V3.1、V3.0、普通版 V7.1 / V7.0 使用同一张证书 `85cd8baf...a8744`；已装 V3.1 / V3.0 可直接覆盖，V2.5 旧证书需先卸载。
- V3.2 已构建并做静态校验；本轮没有安卓真机，未做真机联网验证。

## 许可

原创部分 CC BY-NC-SA 4.0；上游 FUCK-GDUF 的 MIT 部分继续按 MIT；ZXing 按 Apache-2.0。
