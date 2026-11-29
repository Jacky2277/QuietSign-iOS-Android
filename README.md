# 静签 Special V3.1

静签的独立界面版本，包名 `com.gduf.chuxiao.special`，可以与普通版同时安装。

> ⚠️ 非官方项目：与广东金融学院、易班、易广金及其关联方没有隶属、合作或授权关系。签到与出入都会向学校系统真实提交记录，请仅用于本人账号，并自行遵守校规与法律。

## V3.1 修复了什么

V3.0 的批量签到被写成了“未到开窗时间先挂起，保持本页等到开窗再自动提交”。这不是需求，也把普通版 / iOS 已经做好的直接提交流程改复杂了。

V3.1 已移除这段等待逻辑：

- 勾选课程后点「批量签到」，未到开窗时间也会立即提交，不再要求停留在当前页面。
- 课程状态不再把未开窗课程标成「未开始」，统一为「待签」。
- 批量结果不再出现「等待」计数；未到时间的课程会直接走签到请求。
- 普通版 V7 / iOS 的签到路径保持不变。

底包仍是 **Special V2.5**；V3.0 的跨天返校守卫保留，V3.1 只改签到交互和版本号，不重做 UI。

## 跨天返校守卫

发起「出校超时（申请进校）」前：

1. `prepareSession()` 准备会话，再 `checkReturnState()` 判断最近一条带 `useTime` 的记录；
2. 区分 `ON_CAMPUS`、`OUT_NORMAL`、`OUT_OVERDUE`、`UNKNOWN` 四种状态；
3. 在校 / 正常出校直接拦截；超时未归走原提交确认；状态不明走二次确认；
4. `runOverdue(String sid)` 使用已经取得的 sid，不重复登录；
5. `applyOverdueReturn()` 优先使用 save 返回的 `outSchoolID`，按当天 + `CXCS` / `outTypeName` 含「超时」选记录；
6. `loadQRForRecordWithRetry()` 只查 `type=入`，失败等 1.5 秒重试一次。

## 下载

| 平台 | 安装包 | 版本 | SHA-256 |
|---|---|---|---|
| Android 8.0+ | [QuietSign-Special-V3.1.apk](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/download/special-v3.1/QuietSign-Special-V3.1.apk) | V3.1 / code 31 | `8702B3E6915BA2D22A8B1D530F7EFF183D518B371B4D4F2154A0BB46D061D547` |

APK 509,161 字节；应用名「静签 Special」；minSdk 26，targetSdk 34。

### 签名与升级

Special V3.1、Special V3.0 与普通版 V7.0 使用同一张证书：

```text
SHA-256: 85cd8baf8f8b98bc7e3aab1571a5729d50f6fcf43b900e8b7c9943f70c7a8744
```

- 已装 Special V3.0：可以直接覆盖安装 V3.1，不需要卸载。
- 仍在使用 Special V2.5：V2.5 使用旧证书，必须先卸载再安装 V3.1；卸载会清掉本地 token 和设置。
- 普通版与 Special 版包名不同，卸载 Special 不会影响普通版数据。

## 源码结构

```text
special
├─ android/
│  ├─ AndroidManifest.xml
│  ├─ build.ps1
│  ├─ build.sh
│  ├─ keystore.properties.example
│  ├─ libs/zxing-core-3.5.3.jar
│  ├─ res/
│  ├─ README.md
│  └─ src/com/gduf/chuxiao/special/   10 个 Special 源文件
└─ special-source/
   └─ QuietSign-Special-V3.1-source.zip
```

## 构建

```powershell
cd android
pwsh ./build.ps1 -VersionName V3.1 -VersionCode 31
# 产物：build/aligned.apk（未签名）
```

`build.ps1` 以脚本所在目录为工程目录，会自动查找 Android SDK 的 `build-tools` 和 `platforms/android-*/android.jar`；也可以通过 `ANDROID_HOME` / `ANDROID_SDK_ROOT` 指定 SDK。

- 签名密钥库不入库；仓库只提供 `keystore.properties.example`。
- 签名单独用 `apksigner` 完成。
- V3.1 已构建并做静态校验；本轮没有真机 / 模拟器，未做真机联网验证。

## 许可

原创部分与仓库其他部分一致：CC BY-NC-SA 4.0。上游 FUCK-GDUF 的 MIT 部分继续按 MIT；ZXing 按 Apache-2.0。
