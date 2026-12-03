# 静签 Android 端源码

手写构建，不依赖 Gradle / Android Studio，用 SDK 自带的 `aapt2 + javac + d8 + zipalign` 编译打包；签名单独用 `apksigner`。

> ⚠️ 服务端脚本 `server/` 已废弃，仅供协议研究参考；本目录只负责 Android 客户端。

## 两条版本线

| | 普通版 | Special 版 |
|---|---|---|
| 分支 | `main` | `special` |
| 包名 | `com.gduf.chuxiao` | `com.gduf.chuxiao.special` |
| 应用名 | 静签 | 静签 Special |
| 源码 | `src/com/gduf/chuxiao/`，10 个源文件 | `special/special-source/` 或 `special-source/` 的源码包，10 个源文件 |
| 底包 | V6.8 | Special V2.5 |
| 差异 | 原版首页、凭证卡与批量签到；V7 新增跨天返校守卫 | 重做首页 / 凭证页 / 注意事项，签到底部 sheet；V3 新增同一守卫 |

两个包名不同，可以同时安装；应用数据、token 与登录状态互相独立。

## 结构

```text
AndroidManifest.xml          应用清单（应用名「静签」，包名 com.gduf.chuxiao）
build.ps1                    Windows 构建脚本（compile → link → javac → d8 → 打包 → zipalign）
build.sh                     Linux / macOS 等价脚本
keystore.properties.example  签名配置模板（复制为 keystore.properties 后填自己的口令）
src/com/gduf/chuxiao/        普通版 10 个源文件
special-source/              Special 版源码包（仅 special 分支）
libs/zxing-core-3.5.3.jar    ZXing（二维码编解码，Apache-2.0）
res/anim/                    转场：slide_up_in / slide_down_out / stay
res/values/                  主题色、SignTheme / SheetTheme 动画样式
res/drawable/                图标（自适应前景 + 传统图标）
res/mipmap-*/                各密度图标（48 / 72 / 96 / 144 / 192）
res/mipmap-anydpi-v26/       自适应图标描述
```

## 普通版模块

| 文件 | 作用 |
|---|---|
| `MainActivity.java` | 首页：设备状态卡、凭证卡、二维码 `CornerFrame` 四角 L 框、运行日志入口、注意事项、自绘 M3 弹窗、深浅主题；V7 跨天返校守卫 |
| `SignActivity.java` | 签到考勤页：课程列表、批量签到、扫码签到、下滑退出转场 |
| `YgjClient.java` | 易广金接口层：登录、课表、当前课程、造码、提交、设备状态；V7 客户端已补 3 参数 `prepare()` 包装 |
| `PwdLoginActivity.java` | 易班账号密码登录（本地 RSA PKCS1 加密后调 `passport/login`） |
| `LoginWebActivity.java` | 网页登录兜底 |
| `ScanActivity.java` | 扫码（ZXing） |
| `QrGen.java` | 本地生成签到二维码 |
| `RootToken.java` | root 环境下一键读取本机 `loginToken` |
| `LogActivity.java` | 运行日志页 |
| `Logx.java` | 日志工具 |

## Special 版模块

Special 以 Special V2.5 为底包，协议层保持一致，主要差异：

| 文件 | 作用 |
|---|---|
| `special/MainActivity.java` | 新首页：去掉底部双主按钮与右上 `···`，新增关于作者、按课程分段的今日进度、完整注意事项与三状态 chip；V3 新增跨天返校守卫 |
| `special/SignActivity.java` | 底部「选择课程」sheet：默认只勾当前可签课程，批量跳过未开始 / 已截止，成功回传首页绿色条 |
| `special/LogActivity.java` / `special/Logx.java` | Special 版运行日志页与日志工具 |

其余 `PwdLoginActivity`、`LoginWebActivity`、`ScanActivity`、`QrGen`、`RootToken`、`YgjClient` 与普通版同构。

## V7 / V3 的跨天返校守卫

普通版 V7.1：

- `doOverdue()` → `prepareSession()` → `checkReturnState()`；
- `checkReturnState()` 先取 `getMyOutSchool` 的申报列表，再对最近最多 6 条申报逐条调用 `getPassRecord`，分别查「出」「入」两个方向；
- 按真实 `useTime` 取最新一条已使用记录，区分 `ON_CAMPUS` / `OUT_NORMAL` / `OUT_OVERDUE` / `UNKNOWN`；
- `ON_CAMPUS`、`OUT_NORMAL` 直接拦截；`OUT_OVERDUE` 弹原提交确认；`UNKNOWN` 弹二次确认；
- `runOverdue(String sid)` 使用已取得的 sid，不再重复登录；
- `applyOverdueReturn()` 优先使用 save 返回的 `outSchoolID`，按当天 + `CXCS` / `outTypeName` 含「超时」选记录；
- `loadQRForRecordWithRetry()` 只查 `type=入`，失败等 1.5 秒重试一次。

Special V3 使用同一套方法；与 V2.5 对比只新增 `checkReturnState`、`handleOverdueError`、`loadQRForRecordWithRetry`、`selectOverdueRecord`，没有删除原有方法。

## 构建

```powershell
cd android
pwsh ./build.ps1 -VersionName 7.1 -VersionCode 71
# 产物：build/aligned.apk（未签名）
```

要点：

- 需要 Android SDK（`build-tools`、`platforms/android-*`）与 JDK 11 以上；
- `build.ps1` 以脚本所在目录为工程目录，自动查找 `build-tools` 与 `android.jar`；也可用 `ANDROID_HOME` / `ANDROID_SDK_ROOT` 指定 SDK；
- `build.ps1` 只产出 `build/aligned.apk`，签名是单独一步；
- **签名密钥库不入库**：仓库里没有 `quietsign-release.keystore`，请按 `keystore.properties.example` 配置自己的 keystore 后再签；
- 普通版与 Special 版使用不同包名，但可以复用同一张签名证书；
- `res/mipmap-*`、`res/drawable` 中的图标可直接复用；Special 版图标为蓝底白色「清单 + 勾」。

## 签名与发布注意

V7.1 普通版使用新证书：

```text
SHA-256: 85cd8baf8f8b98bc7e3aab1571a5729d50f6fcf43b900e8b7c9943f70c7a8744
```

旧 V6.x 证书为：

```text
SHA-256: 6ce7fac36f2feed316d2b74e9640a6805c427a196a8499470f62cb16f95123f7
```

两张证书不同，V7.1 **不能**直接覆盖旧 V6.x；V7.1 与 V7.0 同证书，已装 V7.0 可以直接覆盖。Special V3.2 也不能直接覆盖 Special V2.5，但可以覆盖 V3.1 / V3.0。发布时请保留这条升级说明，避免用户误以为可以直接覆盖。

## 第三方

- [ZXing](https://github.com/zxing/zxing)（Apache-2.0）：安卓端二维码解码。
- [qrcode-generator](https://github.com/kazuhikoarase/qrcode-generator)（MIT）：Scriptable 端二维码生成。
- CoreImage（iOS 系统框架）：iOS 端二维码生成。

## 许可

原创部分与仓库其他部分一致：CC BY-NC-SA 4.0，见根目录 [`LICENSE`](../LICENSE)。上游 FUCK-GDUF 的 MIT 部分继续按 MIT；ZXing 按 Apache-2.0。
