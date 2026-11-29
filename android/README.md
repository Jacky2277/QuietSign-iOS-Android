# 静签 Special Android 端源码

Special 版 Android 客户端，包名 `com.gduf.chuxiao.special`。手写构建，不依赖 Gradle / Android Studio。

> 底包是 **Special V2.5**。V3.0 只加跨天返校守卫，不重做 UI。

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
| `SignActivity.java` | 底部「选择课程」sheet：默认只勾当前可签课程；批量跳过未开始 / 已截止；成功回传首页绿色条 |
| `YgjClient.java` | 易广金接口层：登录、课表、当前课程、造码、提交、设备状态 |
| `PwdLoginActivity.java` | 易班账号密码登录（本地 RSA PKCS1 加密后调 `passport/login`） |
| `LoginWebActivity.java` | 网页登录兜底 |
| `ScanActivity.java` | 扫码（ZXing） |
| `QrGen.java` | 本地生成签到二维码 |
| `RootToken.java` | root 环境下一键读取本机 `loginToken` |
| `LogActivity.java` | 运行日志页 |
| `Logx.java` | 日志工具 |

## 跨天返校守卫

- `doOverdue()` → `prepareSession()` → `checkReturnState()`；
- 按最近一条带 `useTime` 的记录区分 `ON_CAMPUS` / `OUT_NORMAL` / `OUT_OVERDUE` / `UNKNOWN`；
- `ON_CAMPUS`、`OUT_NORMAL` 直接拦截；`OUT_OVERDUE` 弹原提交确认；`UNKNOWN` 弹二次确认；
- `runOverdue(String sid)` 使用已取得的 sid，不重复登录；
- `applyOverdueReturn()` 优先使用 save 返回的 `outSchoolID`，按当天 + `CXCS` / `outTypeName` 含「超时」选记录；
- `loadQRForRecordWithRetry()` 只查 `type=入`，失败等 1.5 秒重试一次。

## 与 V2.5 的差异

文件树没有新增 / 删除，只有：

- `MainActivity.java`：只新增 `checkReturnState`、`handleOverdueError`、`loadQRForRecordWithRetry`、`selectOverdueRecord` 四个方法，没有删除原有方法；
- `PwdLoginActivity.java`：只改版本脚注；
- `build.ps1`：只改版本号和工程路径。

界面特征计数与 V2.5 一致：设备状态 11、官方易班 7、5.1.8 14、注意事项 2、设备机型 1、关于作者 1、运行日志 5；差异只有 `V2.5→V3.0` 和 `跨天返校 2→7`。

## 构建

```powershell
cd android
pwsh ./build.ps1 -VersionName V3.0 -VersionCode 30
# 产物：build/aligned.apk（未签名）
```

需要 Android SDK（`build-tools`、`platforms/android-*`）与 JDK 11 以上。`build.ps1` 以脚本所在目录为工程目录，自动查找 SDK；也可用 `ANDROID_HOME` / `ANDROID_SDK_ROOT` 指定。

- 签名密钥库不入库；仓库只提供 `keystore.properties.example`。
- `build.ps1` 只产出 `build/aligned.apk`，签名单独用 `apksigner`。
- V3.0 使用新证书 `85cd8baf...a8744`，不能直接覆盖 V2.5；发布时请保留这条升级说明。

## 许可

原创部分 CC BY-NC-SA 4.0；上游 FUCK-GDUF 的 MIT 部分继续按 MIT；ZXing 按 Apache-2.0。
