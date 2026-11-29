# 静签 Special V3.0

静签的独立界面版本，包名 `com.gduf.chuxiao.special`，可以与普通版同时安装。

> ⚠️ 非官方项目：与广东金融学院、易班、易广金及其关联方没有隶属、合作或授权关系。签到与出入都会向学校系统真实提交记录，请仅用于本人账号，并自行遵守校规与法律。

## 这次 V3.0 改了什么

**底包是 Special V2.5，不是普通版 V6.5，也不是普通版 V7.0。**

- 与 V2.5 的文件树对比：没有新增 / 删除文件，只有 `MainActivity.java`、`PwdLoginActivity.java`、`build.ps1` 三个文件变化。
- `MainActivity` 只新增四个方法：`checkReturnState`、`handleOverdueError`、`loadQRForRecordWithRetry`、`selectOverdueRecord`；没有删除任何原有方法。
- `PwdLoginActivity` 只改版本脚注；`build.ps1` 只改版本号和工程路径。
- 界面特征与 V2.5 保持一致：设备状态 11、官方易班 7、5.1.8 14、注意事项 2、设备机型 1、关于作者 1、运行日志 5；差异只有 `V2.5→V3.0` 和 `跨天返校 2→7`。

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
| Android 8.0+ | [QuietSign-Special-V3.0.apk](https://github.com/Jacky2277/QuietSign-iOS-Android/releases/download/special-v3.0/QuietSign-Special-V3.0.apk) | V3.0 / code 30 | `834588E56BF6DC2DB3DD04EAC60EE6A803BC100FEBBC6AC48EAB051D034F9C67` |

APK 509,161 字节；应用名「静签 Special」；minSdk 26，targetSdk 34。

### 签名与升级

Special V3.0 使用新证书：

```text
SHA-256: 85cd8baf8f8b98bc7e3aab1571a5729d50f6fcf43b900e8b7c9943f70c7a8744
```

它不能直接覆盖 Special V2.5。需要先卸载 V2.5，再安装 V3.0。普通版与 Special 版包名不同，卸载 Special 不会影响普通版数据。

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
   └─ QuietSign-Special-V3.0-source.zip
```

## 构建

```powershell
cd android
pwsh ./build.ps1 -VersionName V3.0 -VersionCode 30
# 产物：build/aligned.apk（未签名）
```

`build.ps1` 以脚本所在目录为工程目录，会自动查找 Android SDK 的 `build-tools` 和 `platforms/android-*/android.jar`；也可以通过 `ANDROID_HOME` / `ANDROID_SDK_ROOT` 指定 SDK。

- 签名密钥库不入库；仓库只提供 `keystore.properties.example`。
- 签名单独用 `apksigner` 完成。
- Special V3.0 的 APK 已构建并静态校验；本轮没有真机 / 模拟器，未做真机联网验证。

## 许可

原创部分与仓库其他部分一致：CC BY-NC-SA 4.0。上游 FUCK-GDUF 的 MIT 部分继续按 MIT；ZXing 按 Apache-2.0。
