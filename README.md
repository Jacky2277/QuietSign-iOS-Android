# 静签 QuietSign

把「易广金」的签到与出入凭证，收进一个精简的 App。

广东金融学院非官方客户端 · Android / iOS · 账号密码登录 · 出校码 · 签到考勤

[![Release](https://img.shields.io/badge/Release-v7.0%20%2F%20Special%20V3.0-2f81f7?style=flat-square)](https://github.com/Jacky2277/QuietSign-iOS-Android/releases)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20%7C%20iOS%2015.0%2B-34c759?style=flat-square)](https://github.com/Jacky2277/QuietSign-iOS-Android)
[![Language](https://img.shields.io/badge/Language-Java%20%2B%20Objective--C-f59e0b?style=flat-square)](https://github.com/Jacky2277/QuietSign-iOS-Android)
[![License](https://img.shields.io/badge/License-CC%20BY--NC--SA%204.0-8b5cf6?style=flat-square)](https://github.com/Jacky2277/QuietSign-iOS-Android/blob/main/LICENSE)

> ⚠️ **非官方项目**：与广东金融学院、易班、易广金及其关联方没有隶属、合作或授权关系。签到与出入都会向学校系统真实提交记录，请仅用于本人账号，并自行遵守校规与法律。
>
> 🧪 **服务端脚本已废弃**：`server/` 仅作协议研究与学习参考，不再维护，接口随时可能失效。若你仍要使用，请自行审查、修改、加固并承担全部风险。

## ✨ 核心特性

- 🎫 **出校 / 入校凭证**：登录一次，点「生成凭证」直接出示二维码；二维码随服务端校验动态刷新。
- 🔄 **方向自动跟随**：出校后再次生成，自动切换为入校凭证，不需要手动选出 / 入方向。
- 🌙 **跨天返校**：按学校流程提交「出校超时（申请进校）」，生成入校码。
- 🛡️ **跨天返校状态守卫（V7 新增）**：发起超时返校前先判断最近一条带 `useTime` 的记录，区分在校、正常出校、超时未归和无法判断四种状态；在校 / 正常出校直接拦截，超时未归走原提交确认，状态不明走二次确认，避免误提交。
- 📅 **今日课表**：拉取当天课程与每节课的签到窗口，不再靠记忆判断能不能签。
- ✅ **批量签到**：勾选课程后一次提交。普通版会保留未开窗课程并到点提交；Special 版默认只勾当前可签课程。
- 📷 **扫码兜底**：班委临时发码时，仍可调用相机扫描签到二维码。
- 🧩 **双版本线**：普通版保持 V6.8 的原版交互；Special 版重做首页、凭证页与签到流程，两个包名不同，可以同时安装。
- 🔐 **凭据只在本机**：token 保存在本机，不经过本项目服务器；没有账号系统，也没有云端后端。
- 🎨 **深浅双主题**：Material 3 蓝色体系，跟随系统深浅色切换。

## 🧩 两个版本线怎么选

| | 普通版 | Special 版 |
|---|---|---|
| 分支 | `main` | `special` |
| 包名 | `com.gduf.chuxiao` | `com.gduf.chuxiao.special` |
| 应用名 | 静签 | 静签 Special |
| 首页 | V6.8 原版结构：顶部运行日志 / ··· 、凭证卡、底部操作入口 | 重做：去掉底部双主按钮与右上 ··· ，新增「关于作者」，今日进度按课程分段 |
| 凭证页 | 原版凭证卡 | 二维码居中，移除「保存到相册」，只保留全宽刷新 |
| 签到 | 勾选今日课程，未开窗课程挂起到点提交 | 底部「选择课程」sheet，默认只勾当前可签课程；批量时跳过未开始 / 已截止 |
| 注意事项 | V6.8 版说明（含易班 5.1.8 必读） | 完整 6 节 + 三枚设备状态 chip，只保留「我已知晓」 |
| 适合谁 | 习惯原版布局、想要稳定更新 | 喜欢新界面、需要更直接的签到流程 |

> 💡 两个包名不同，可以同时安装；但应用数据、token、登录状态彼此独立，需要分别登录或粘贴 token。

## 📲 下载与安装

| 版本 | 平台 | 安装包 | 版本号 | 安装方式 |
|---|---|---|---|---|
| 普通版 | Android 8.0+ | [QuietSign-v7.0.apk](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/download/v7.0/QuietSign-v7.0.apk) | 7.0 / code 70 | 见下方「签名与升级注意」 |
| Special 版 | Android 8.0+ | [QuietSign-Special-V3.0.apk](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/download/special-v3.0/QuietSign-Special-V3.0.apk) | V3.0 / code 30 | 独立包名，可与普通版共存 |
| iOS | iOS 15.0+ | [QuietSign-v7.0-unsigned.ipa](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/download/v7.0/QuietSign-v7.0-unsigned.ipa) | 7.0 / build 70 | 未签名，需 Sideloadly / ESign / AltStore 等自签安装 |

**校验值**

```text
QuietSign-v7.0.apk
427,241 B
BEE8BA5FF884DF5C52F197F0861E4367E012210AC1082557D3F7BF91F7DDB1AF

QuietSign-Special-V3.0.apk
509,161 B
834588E56BF6DC2DB3DD04EAC60EE6A803BC100FEBBC6AC48EAB051D034F9C67

QuietSign-v7.0-unsigned.ipa
310,489 B
7241CBF3DED3F4A65ED1C8846FBF8C766B028E3CB196A58F7F513994666DB89C
```

> V7.0 的 Android 包与 iOS 包均完成构建和静态校验；本轮没有可用真机 / 模拟器，未做真机联网验证。

## 🔐 签名与升级注意

**Android 普通版 V7.0 使用了新签名证书，不能直接覆盖旧 V6.x。**

- V7.0 证书 SHA-256：`85cd8baf8f8b98bc7e3aab1571a5729d50f6fcf43b900e8b7c9943f70c7a8744`
- 旧 V6.x 证书 SHA-256：`6ce7fac36f2feed316d2b74e9640a6805c427a196a8499470f62cb16f95123f7`
- 由于证书不同，Android 会拒绝把 V7.0 覆盖安装到旧 V6.x 上。需要先卸载旧版，再安装 V7.0。卸载会清除本机保存的 token、账号与日志，请先确认自己可以重新登录或重新粘贴 token。
- **不要**为了覆盖安装去使用旧证书重签 V7.0；公开包以本页 SHA-256 为准。

**Special V3.0 也使用同一张新证书，不能直接覆盖 Special V2.5。** 需要先卸载 V2.5，再安装 V3.0；普通版与 Special 版包名不同，互不影响。

**iOS 包未签名。** 更新时用同一张证书覆盖安装；换证书要先卸载。Sideloadly / ESign / AltStore 等工具的使用风险由使用者自行承担。

## 🆕 V7.0 / Special V3.0 更新内容

### Android 普通版 V7.0

- **底包纠正**：V7 以 **V6.8** 为 UI 与源码底包重建，不再使用 V6.6 底包；首页设备状态卡、官方易班 Bug / 5.1.8 必读、状态 chip 全部保留。
- **跨天返校守卫**：`doOverdue()` 先 `prepareSession()` 再 `checkReturnState()`；按最近一条带 `useTime` 的记录区分 `ON_CAMPUS` / `OUT_NORMAL` / `OUT_OVERDUE` / `UNKNOWN`。
- **取码重试**：`loadQRForRecordWithRetry()` 只查 `type=入`，失败等 1.5 秒重试一次，减少二维码区域空白。
- **记录选择**：`applyOverdueReturn()` 优先使用 save 返回的 `outSchoolID`，按当天 + `CXCS` / `outTypeName` 含「超时」选记录。
- **版本**：`7.0 / code 70`，应用名「静签」，包名 `com.gduf.chuxiao`，minSdk 26，targetSdk 34。
- **APK**：427,241 字节；SHA-256 `BEE8BA5FF884DF5C52F197F0861E4367E012210AC1082557D3F7BF91F7DDB1AF`。

### Android Special V3.0

- **底包**：以 **Special V2.5** 为底包，与 V2.5 的文件树相比没有新增 / 删除文件，仅 `MainActivity.java`、`PwdLoginActivity.java`、`build.ps1` 三个文件变化。
- **只增不减**：`MainActivity` 只新增 `checkReturnState`、`handleOverdueError`、`loadQRForRecordWithRetry`、`selectOverdueRecord` 四个方法，没有删除原有方法；`PwdLoginActivity` 只改版本脚注；`build.ps1` 只改版本号和工程路径。
- **界面特征保持不变**：设备状态 11、官方易班 7、5.1.8 14、注意事项 2、设备机型 1、关于作者 1、运行日志 5 与 V2.5 一致；差异只有 `V2.5→V3.0` 和 `跨天返校 2→7`。
- **版本**：`V3.0 / code 30`，应用名「静签 Special」，包名 `com.gduf.chuxiao.special`。
- **APK**：509,161 字节；SHA-256 `834588E56BF6DC2DB3DD04EAC60EE6A803BC100FEBBC6AC48EAB051D034F9C67`。

### iOS V7.0

- 基于 iOS v6.6，新增跨天返校守卫；界面与协议层沿用 v6.6。
- Bundle ID `com.gduf.quietsign`，`CFBundleExecutable=GDUFQR`，版本 `7.0 / build 70`。
- 未签名 IPA：310,489 字节；SHA-256 `7241CBF3DED3F4A65ED1C8846FBF8C766B028E3CB196A58F7F513994666DB89C`。
- 本轮没有真机验证；跨天返校逻辑与 Android 同源，但 iOS 端仍需自签后实测。

## 💡 易班 5.1.8 必读

易班 / 易广金官方版本存在已知设备绑定 Bug。若想减少「设备已经被绑定，需要联系导员解绑」一类问题，建议按下面步骤操作：

1. 若当前易班版本高于 5.1.8，先卸载，再安装 5.1.8；低于 5.1.8 可忽略。
2. 安装后登录易班，再进入易广金，绑定你当前使用的设备。
3. 绑定完成后不要再更新易广金。
4. 回到静签，再登录 / 粘贴 token 使用。

备用包：[yiban-5.1.8.apk](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/download/v6.8/yiban-5.1.8.apk)（仅作版本降级备用，版权归易班官方）。

## 🗂 源码结构

```text
main
├─ android/          普通版 Android 源码（手写 aapt2 + javac + d8 构建，10 个源文件）
├─ src/              iOS 源码（gzip + base64）与图标、Info.plist
├─ docs/             协议文档与截图
├─ server/           已废弃的服务端研究脚本
└─ tools/            构建与解包脚本

special
├─ android/          Special 版源码（10 个源文件，包路径 com/gduf/chuxiao/special）
└─ special-source/   Special 源码归档
```

- 普通版与 Special 版共用同一套易广金协议层，差异集中在首页、凭证页、注意事项与签到交互。
- Android 不依赖 Gradle / Android Studio；签名密钥库不入库。
- iOS 使用 clang 交叉编译，`src/Info.plist` 的 `CFBundleExecutable` 必须与产物名一致。
- `src/main.m.gz.b64` 是 `main.m` 的 gzip + base64 包装；`src/main.m.sha256` 是解压后 `main.m` 的 SHA-256。

## 构建 Android

```powershell
cd android
pwsh ./build.ps1 -VersionName 7.0 -VersionCode 70
# 产物：build/aligned.apk（未签名）
# 签名请用自己的 keystore，密钥库不要提交
```

`build.ps1` 以脚本所在目录为工程目录，会自动查找 Android SDK 的 `build-tools` 和 `platforms/android-*/android.jar`；也可以通过 `ANDROID_HOME` / `ANDROID_SDK_ROOT` 指定 SDK。

## 构建 iOS

```powershell
pwsh ./tools/unpack.ps1
$env:QS_TOOLCHAIN = 'D:\path\to\toolchain'
pwsh ./build.ps1
# 产物：build/QuietSign-unsigned.ipa
```

## 🔐 登录与凭据

支持三种方式：

1. **易班账号密码登录（推荐）**：手机号 + 密码在本地加密后换 token，不用抓包、不用 root。
2. **手动粘贴 loginToken**：从 ProxyPin / Stream 等抓包工具复制 32 位 token。
3. **一键读取本机 token（Android，需 root）**：从已登录的易班 App 内存读取。

`loginToken` 是账号级凭据，和易班登录会话绑定。同一账号在别处重新登录（包括在静签里用账号密码登录）会让旧 token 立即失效，这是服务端 revoke，不是本地删除。

token、Cookie 只保存在本机；不要截图分享，也不要把 `state.json`、`qr.txt`、`*.log`、keystore 提交到仓库。

## 📦 历史版本

- [v6.8 Release](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/tag/v6.8)：Android V6.8 + iOS V6.6
- [special-v2.5 Release](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/tag/special-v2.5)：Special V2.5
- [archive-v2.6-v6.5 Release](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/tag/archive-v2.6-v6.5)：v2.6–v6.5 历史归档

旧接口变更后，历史包可能已经无法使用；历史包仅作留档，不再维护。

## 🧩 第三方

- [ZXing](https://github.com/zxing/zxing)（Apache-2.0）：安卓端二维码解码。
- [qrcode-generator](https://github.com/kazuhikoarase/qrcode-generator)（MIT）：Scriptable 端二维码生成。
- CoreImage（iOS 系统框架）：iOS 端二维码生成。

## 📄 许可协议

本项目原创部分采用 [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/)；完整法律文本见 [LICENSE](LICENSE)。

| 内容 | 说明 |
|---|---|
| 允许 | 转载、二次开发、修改、重新编译、自行签名分发（含带改动的版本） |
| 必须 | 注明原作者 **Jacky**（GitHub: [Jacky2277](https://github.com/Jacky2277)）及本仓库链接；修改过的说明改了哪里 |
| 禁止 | 任何商业用途：售卖 APK/IPA、付费下载、收费代签或代跑、广告与引流变现、捆绑进付费产品或服务 |
| 衍生作品 | 必须以同一协议 CC BY-NC-SA 4.0 发布，不得改成更宽松的协议 |

- 上游 [FUCK-GDUF](https://github.com/Jacky2277/FUCK-GDUF) 为 MIT；来自上游的 MIT 部分继续按 MIT 使用，本项目新增与重构部分按 CC BY-NC-SA 4.0。
- ZXing 按 Apache-2.0；qrcode-generator 与 [luoyily/yiban-reverse](https://github.com/luoyily/yiban-reverse) 按 MIT。
- 「静签」名称与「Q + 对勾」图标不在 CC 许可范围内，不得用于标识衍生版本或暗示官方背书。
- 自愿打赏不视为商业使用；「付费才能用」「付款解锁功能」属于商业使用。

## ⚠️ 免责声明

本项目是个人学习与技术研究用途的非官方客户端，与广东金融学院、易班、易广金及其关联方没有任何隶属、合作或授权关系。

- **签到会真实提交考勤记录，生成凭证会真实产生出入记录**；请只用于本人账号，不要代签、批量刷记录或伪造信息。
- 使用本项目产生的考勤 / 出入记录、账号异常、设备绑定变更、纪律处分或其他后果，由使用者自行承担。
- 易班 / 易广金的接口、页面与风控可能随时变化，作者不保证功能持续可用，也不承诺维护或技术支持。
- 请遵守学校规章制度、学院要求与当地法律法规；如学校或相关平台认为本项目不当，请联系作者停止维护并删除相关内容。
- 本项目按「按原样」提供，不附带任何明示或暗示担保。

## 👥 致谢

- [luoyily/yiban-reverse](https://github.com/luoyily/yiban-reverse) —— 感谢作者 luoyily。v5.0 的「账号密码登录」完全是顺着这份逆向成果做出来的：`LoginUtil.login()` 的完整参数表、`ct/app/v/sig/apn/identify/sversion` 各字段含义、4096 位 RSA 加密公钥、`getSig()` 的取值，全都来自这个仓库。
- [FUCK-GDUF](https://github.com/Jacky2277/FUCK-GDUF) —— 项目起点与出入码思路来源。
