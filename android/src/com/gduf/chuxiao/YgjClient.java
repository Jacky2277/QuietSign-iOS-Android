package com.gduf.chuxiao;

import android.os.Build;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
class YgjClient {
    static final String BASE = "https://ygj.gduf.edu.cn";
    static final String UA = "Mozilla/5.0 (iPhone; CPU iPhone OS 18_7 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15E148 yiban_iOS/5.2.5(5104)";
    Map<String, String> gh;
    final Map<String, String> cookies = new LinkedHashMap();
    String studentID = "";
    String lastError = "";
    DeviceStatus status = new DeviceStatus();

    YgjClient() {
    }

    static String deviceModel() {
        return Build.MANUFACTURER + ":" + Build.MODEL;
    }

    static String shortUrl(String str) {
        try {
            int iIndexOf = str.indexOf(47, str.indexOf("://") + 3);
            return iIndexOf > 0 ? str.substring(iIndexOf) : str;
        } catch (Throwable th) {
            return str;
        }
    }

    static class DeviceStatus {
        int rows = 0;
        int activeCount = 0;
        int pendingCount = 0;
        String activeId = "";
        String activeUuid = "";
        String activeModel = "";
        String activeSys = "";
        String activeApp = "";
        final List<String> activeModels = new ArrayList();
        final List<String> activeUuids = new ArrayList();
        String pendingId = "";
        String pendingModel = "";
        String pendingUuid = "";
        String error = "";
        boolean loaded = false;

        DeviceStatus() {
        }

        boolean isBoundThisDevice(String str) {
            if (str == null) {
                return false;
            }
            for (String str2 : this.activeModels) {
                if (str2 != null && str2.equalsIgnoreCase(str)) {
                    return true;
                }
            }
            return false;
        }

        boolean uuidTooLong() {
            return this.activeUuid != null && this.activeUuid.length() > 36;
        }
    }

    static class BindResult {
        boolean ok = false;
        boolean landed = false;
        int code = -1;
        String state = "";
        String msg = "";
        int activeCount = 0;
        String activeId = "";
        String activeUuid = "";

        BindResult() {
        }
    }

    static class Resp {
        int code;
        String body = "";
        String location = null;

        Resp() {
        }
    }

    String cookieHeader() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : this.cookies.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return sb.toString();
    }

    void captureCookies(HttpURLConnection httpURLConnection) {
        String str;
        int iIndexOf;
        for (Map.Entry<String, List<String>> entry : httpURLConnection.getHeaderFields().entrySet()) {
            if (entry.getKey() != null && "set-cookie".equalsIgnoreCase(entry.getKey())) {
                for (String str2 : entry.getValue()) {
                    if (str2 != null && (iIndexOf = (str = str2.split(";", 2)[0]).indexOf(61)) > 0) {
                        this.cookies.put(str.substring(0, iIndexOf).trim(), str.substring(iIndexOf + 1).trim());
                    }
                }
            }
        }
    }

    static String read(InputStream inputStream) throws Exception {
        if (inputStream == null) {
            return "";
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        while (true) {
            int i = inputStream.read(bArr);
            if (i <= 0) {
                inputStream.close();
                return new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
            }
            byteArrayOutputStream.write(bArr, 0, i);
        }
    }

    Resp req(String str, String str2, String str3, Map<String, String> map) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str2).openConnection();
        httpURLConnection.setInstanceFollowRedirects(false);
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setReadTimeout(20000);
        httpURLConnection.setRequestMethod(str);
        httpURLConnection.setRequestProperty("User-Agent", UA);
        httpURLConnection.setRequestProperty("Accept", "text/html,application/json,application/xhtml+xml,*/*");
        httpURLConnection.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
        String strCookieHeader = (map == null || !map.containsKey("Cookie")) ? cookieHeader() : map.get("Cookie");
        if (strCookieHeader != null && !strCookieHeader.isEmpty()) {
            httpURLConnection.setRequestProperty("Cookie", strCookieHeader);
        }
        if (map != null) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                if (!"Cookie".equals(entry.getKey()) && entry.getValue() != null) {
                    httpURLConnection.setRequestProperty(entry.getKey(), entry.getValue());
                }
            }
        }
        if (str3 != null) {
            httpURLConnection.setDoOutput(true);
            byte[] bytes = str3.getBytes(StandardCharsets.UTF_8);
            httpURLConnection.setFixedLengthStreamingMode(bytes.length);
            if (httpURLConnection.getRequestProperty("Content-Type") == null) {
                httpURLConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            }
            OutputStream outputStream = httpURLConnection.getOutputStream();
            outputStream.write(bytes);
            outputStream.close();
        }
        Resp resp = new Resp();
        resp.code = httpURLConnection.getResponseCode();
        captureCookies(httpURLConnection);
        resp.location = httpURLConnection.getHeaderField("Location");
        try {
            resp.body = read(resp.code >= 400 ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream());
        } catch (Exception e) {
        }
        httpURLConnection.disconnect();
        Logx.i("http", str + " " + shortUrl(str2) + " → " + resp.code + (resp.location == null ? "" : " → " + shortUrl(resp.location)));
        return resp;
    }

    static String form(Map<String, String> map) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(URLEncoder.encode(entry.getKey(), "UTF-8")).append('=').append(URLEncoder.encode(entry.getValue() == null ? "" : entry.getValue(), "UTF-8"));
        }
        return sb.toString();
    }

    static Map<String, String> mapOf(String... strArr) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        int i = 0;
        while (true) {
            int i2 = i + 1;
            if (i2 >= strArr.length) {
                return linkedHashMap;
            }
            linkedHashMap.put(strArr[i], strArr[i2]);
            i += 2;
        }
    }

    static String param(String str, String str2) {
        try {
            int iIndexOf = str.indexOf(63);
            if (iIndexOf < 0) {
                return null;
            }
            for (String str3 : str.substring(iIndexOf + 1).split("&")) {
                int iIndexOf2 = str3.indexOf(61);
                if (iIndexOf2 > 0 && str2.equals(str3.substring(0, iIndexOf2))) {
                    return URLDecoder.decode(str3.substring(iIndexOf2 + 1), "UTF-8");
                }
            }
        } catch (Exception e) {
        }
        return null;
    }

    String fetchVerify(String str) throws Exception {
        HashMap map = new HashMap();
        map.put("Authorization", "Bearer " + str);
        map.put("loginToken", str);
        map.put("AppVersion", "5.2.5");
        map.put("Cookie", "client=iOS; loginToken=" + str + "; yiban_user_token=" + str);
        map.put("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
        String str2 = req("GET", "https://f.yiban.cn/iapp378946", null, map).location;
        if (str2 != null && str2.contains("verify_request=")) {
            return param(str2, "verify_request");
        }
        if (str2 != null && (str2.contains("act=iapp378946") || str2.contains("/iapp/index"))) {
            if (str2.startsWith("/")) {
                str2 = "https://f.yiban.cn" + str2;
            } else if (!str2.startsWith("http")) {
                str2 = "https://f.yiban.cn/" + str2;
            }
            Resp respReq = req("GET", str2, null, map);
            if (respReq.location != null && respReq.location.contains("verify_request=")) {
                return param(respReq.location, "verify_request");
            }
        }
        return null;
    }

    String loginOnly(String str) throws Exception {
        this.cookies.clear();
        Logx.i("ygj", "开始登录易广金（只读，token " + (str == null ? 0 : str.length()) + " 位）");
        String strFetchVerify = fetchVerify(str);
        if (strFetchVerify == null || strFetchVerify.isEmpty()) {
            this.lastError = "TOKEN_EXPIRED";
            Logx.w("ygj", "fetchVerify 未拿到 verify_request，判 token 失效");
            throw new Exception("TOKEN_EXPIRED");
        }
        Logx.i("ygj", "verify_request 长度 " + strFetchVerify.length());
        String str2 = "----GDUFBoundary" + System.currentTimeMillis();
        HashMap map = new HashMap();
        map.put("Content-Type", "multipart/form-data; boundary=" + str2);
        map.put("X-Requested-With", "XMLHttpRequest");
        map.put("Cookie", "client=iOS");
        JSONObject jSONObject = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/login.ashx?flag=login", "--" + str2 + "\r\nContent-Disposition: form-data; name=\"loginToken\"\r\n\r\n\r\n--" + str2 + "\r\nContent-Disposition: form-data; name=\"verify_request\"\r\n\r\n" + strFetchVerify + "\r\n--" + str2 + "--\r\n", map).body);
        Logx.i("ygj", "login.ashx code=" + jSONObject.optInt("code") + " msg=" + MainActivity.clean(jSONObject.optString("msg")));
        if (jSONObject.optInt("code") != 0) {
            throw new Exception("易广金登录失败：" + MainActivity.clean(jSONObject.optString("msg")));
        }
        String strOptString = jSONObject.optString("goToUrl", "");
        int iIndexOf = strOptString.indexOf("studentID=");
        String str3 = iIndexOf >= 0 ? strOptString.substring(iIndexOf + 10).split("[^0-9]")[0] : "";
        this.studentID = str3;
        this.cookies.put("client", "iOS");
        if (!str3.isEmpty()) {
            this.cookies.put("studentID", str3);
        }
        this.gh = new HashMap();
        this.gh.put("X-Requested-With", "XMLHttpRequest");
        this.gh.put("Referer", "https://ygj.gduf.edu.cn/ygj2024/student-default.aspx?studentID=" + str3);
        req("GET", BASE + strOptString, null, this.gh);
        Logx.i("ygj", "登录易广金完成，学号 " + str3);
        return str3;
    }

    DeviceStatus readStatus(String str) {
        DeviceStatus deviceStatus = new DeviceStatus();
        try {
            try {
                req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=getNotice", form(mapOf("studentID", str)), this.gh);
            } catch (Exception e) {
                Logx.w("dev", "getNotice 读取失败，不影响设备状态: " + e.getMessage());
            }
            JSONObject jSONObject = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=getStudentDevice", form(mapOf("studentID", str)), this.gh).body);
            if (jSONObject.optInt("code", 0) != 0) {
                deviceStatus.error = "getStudentDevice code=" + jSONObject.optInt("code") + " " + MainActivity.clean(jSONObject.optString("msg"));
            }
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("data");
            if (jSONArrayOptJSONArray != null) {
                deviceStatus.rows = jSONArrayOptJSONArray.length();
                for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                    JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
                    String strOptString = jSONObject2.optString("state");
                    String strOptString2 = jSONObject2.optString("askDelBindDate");
                    String strOptString3 = jSONObject2.optString("delBindDate");
                    if ("1".equals(strOptString)) {
                        deviceStatus.activeCount++;
                        String strOptString4 = jSONObject2.optString("uuid", "");
                        String strOptString5 = jSONObject2.optString("deviceModel", "");
                        deviceStatus.activeModels.add(strOptString5);
                        deviceStatus.activeUuids.add(strOptString4);
                        if (deviceStatus.activeId.isEmpty()) {
                            deviceStatus.activeId = jSONObject2.optString("id", "");
                            deviceStatus.activeUuid = strOptString4;
                            deviceStatus.activeModel = strOptString5;
                            deviceStatus.activeSys = jSONObject2.optString("systemVersion", "");
                            deviceStatus.activeApp = jSONObject2.optString("appVersion", "");
                        }
                    } else {
                        if ("2".equals(strOptString) || (!strOptString2.isEmpty() && strOptString3.isEmpty())) {
                            deviceStatus.pendingCount++;
                            if (deviceStatus.pendingId.isEmpty()) {
                                deviceStatus.pendingId = jSONObject2.optString("id", "");
                                deviceStatus.pendingModel = jSONObject2.optString("deviceModel", "");
                                deviceStatus.pendingUuid = jSONObject2.optString("uuid", "");
                            }
                        }
                    }
                }
            }
            deviceStatus.loaded = deviceStatus.error.isEmpty();
            Logx.i("dev", "设备状态 rows=" + deviceStatus.rows + " active=" + deviceStatus.activeCount + " pending=" + deviceStatus.pendingCount + " activeModel=" + (deviceStatus.activeModel.isEmpty() ? "（无）" : deviceStatus.activeModel) + " activeUuidLen=" + (deviceStatus.activeUuid.isEmpty() ? 0 : deviceStatus.activeUuid.length()));
        } catch (Exception e2) {
            deviceStatus.error = e2.getMessage() == null ? e2.toString() : e2.getMessage();
            Logx.e("dev", "读取设备状态失败", e2);
        }
        this.status = deviceStatus;
        return deviceStatus;
    }

    DeviceStatus readStatusOnly(String str) throws Exception {
        return readStatus(loginOnly(str));
    }

    String prepareReadOnly(String str) throws Exception {
        String strLoginOnly = loginOnly(str);
        readStatus(strLoginOnly);
        return strLoginOnly;
    }

    String prepare(String tok, String fallbackUuid, String fallbackModel) throws Exception {
        return prepareReadOnly(tok);
    }

    String prepare(String tok, String fallbackUuid, String fallbackModel, boolean doBindCheck) throws Exception {
        return prepare(tok, fallbackUuid, fallbackModel);
    }

    static class TempResult {
        boolean ok = false;
        boolean landed = false;
        int code = -1;
        String state = "";
        String msg = "";
        int rowsBefore = 0;
        int activeBefore = 0;
        int rowsAfter = 0;
        int activeAfter = 0;

        TempResult() {
        }
    }

    TempResult tempCheckForQr(String str, String str2, String str3, String str4, String str5) throws Exception {
        TempResult tempResult = new TempResult();
        String strTrim = str2 == null ? "" : str2.trim();
        String strTrim2 = str3 == null ? "" : str3.trim();
        String strTrim3 = str4 == null ? "" : str4.trim();
        String strTrim4 = str5 != null ? str5.trim() : "";
        if (strTrim.length() <= 36) {
            tempResult.code = -2;
            tempResult.msg = "临时校验只接受超过 36 位的 UUID";
            return tempResult;
        }
        if (strTrim2.isEmpty() || strTrim3.isEmpty() || strTrim4.isEmpty()) {
            tempResult.code = -2;
            tempResult.msg = "机型、系统版本、易班版本都不能为空";
            return tempResult;
        }
        String strLoginOnly = loginOnly(str);
        DeviceStatus status = readStatus(strLoginOnly);
        tempResult.rowsBefore = status.rows;
        tempResult.activeBefore = status.activeCount;
        if (!status.error.isEmpty()) {
            tempResult.code = -3;
            tempResult.msg = "设备状态读取失败：" + status.error;
            return tempResult;
        }
        if (status.activeCount > 0) {
            tempResult.code = -4;
            tempResult.msg = "账号已有 active 设备，禁止临时校验";
            return tempResult;
        }
        if (status.pendingCount > 0) {
            tempResult.code = -5;
            tempResult.msg = "有解绑申请待审批，禁止临时校验";
            return tempResult;
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("uuid", strTrim);
        jSONObject.put("deviceModel", strTrim2);
        jSONObject.put("systemVersion", strTrim3);
        jSONObject.put("appVersion", strTrim4);
        Logx.i("dev", "临时出校码校验：uuidLen=" + strTrim.length() + " model=" + strTrim2 + " sys=" + strTrim3 + " app=" + strTrim4);
        JSONObject jSONObject2 = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=checkBindDevice", form(mapOf("deviceData", jSONObject.toString(), "autoBind", "true")), this.gh).body);
        tempResult.code = jSONObject2.optInt("code");
        tempResult.state = jSONObject2.optString("state");
        tempResult.msg = MainActivity.clean(jSONObject2.optString("msg"));
        DeviceStatus status2 = readStatus(strLoginOnly);
        tempResult.rowsAfter = status2.rows;
        tempResult.activeAfter = status2.activeCount;
        int i = status2.rows;
        int i2 = status.rows;
        boolean z = false;
        tempResult.landed = i > i2 || status2.activeCount > 0;
        if (tempResult.code == 0 && !tempResult.landed) {
            z = true;
        }
        tempResult.ok = z;
        if (tempResult.landed) {
            tempResult.msg = "临时校验意外新增了设备记录，已停止";
        }
        Logx.i("dev", "临时出校码校验结果 code=" + tempResult.code + " state=" + tempResult.state + " rows=" + tempResult.rowsBefore + "→" + tempResult.rowsAfter + " active=" + tempResult.activeBefore + "→" + tempResult.activeAfter + " landed=" + tempResult.landed + " msg=" + tempResult.msg);
        return tempResult;
    }

    BindResult bindReal(String str, String str2, String str3, String str4, String str5) throws Exception {
        boolean z;
        BindResult bindResult = new BindResult();
        String strTrim = str2 == null ? "" : str2.trim();
        String strTrim2 = str3 == null ? "" : str3.trim();
        String strTrim3 = str4 == null ? "" : str4.trim();
        String strTrim4 = str5 != null ? str5.trim() : "";
        if (strTrim.isEmpty() || strTrim.length() > 36) {
            bindResult.code = -2;
            bindResult.msg = "UUID 为空或超过 36 位，服务端无法写入";
            return bindResult;
        }
        if (strTrim2.isEmpty() || strTrim3.isEmpty() || strTrim4.isEmpty()) {
            bindResult.code = -2;
            bindResult.msg = "机型、系统版本、易班版本都不能为空";
            return bindResult;
        }
        String strLoginOnly = loginOnly(str);
        DeviceStatus status = readStatus(strLoginOnly);
        if (!status.error.isEmpty()) {
            bindResult.code = -3;
            bindResult.msg = "设备状态读取失败：" + status.error;
            return bindResult;
        }
        if (status.activeCount > 0) {
            bindResult.code = -4;
            bindResult.msg = "账号已有 active 设备，禁止写入";
            bindResult.activeCount = status.activeCount;
            return bindResult;
        }
        if (status.pendingCount > 0) {
            bindResult.code = -5;
            bindResult.msg = "有解绑申请待审批，禁止写入";
            return bindResult;
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("uuid", strTrim);
        jSONObject.put("deviceModel", strTrim2);
        jSONObject.put("systemVersion", strTrim3);
        jSONObject.put("appVersion", strTrim4);
        Logx.i("dev", "真实绑定写入：uuidLen=" + strTrim.length() + " model=" + strTrim2 + " sys=" + strTrim3 + " app=" + strTrim4);
        JSONObject jSONObject2 = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=checkBindDevice", form(mapOf("deviceData", jSONObject.toString(), "autoBind", "true")), this.gh).body);
        bindResult.code = jSONObject2.optInt("code");
        bindResult.state = jSONObject2.optString("state");
        bindResult.msg = MainActivity.clean(jSONObject2.optString("msg"));
        if (bindResult.code != 0) {
            Logx.w("dev", "真实绑定失败 code=" + bindResult.code + " state=" + bindResult.state + " msg=" + bindResult.msg);
            return bindResult;
        }
        DeviceStatus status2 = readStatus(strLoginOnly);
        bindResult.activeCount = status2.activeCount;
        bindResult.activeId = status2.activeId;
        bindResult.activeUuid = status2.activeUuid;
        Iterator<String> it = status2.activeUuids.iterator();
        while (true) {
            if (!it.hasNext()) {
                z = false;
                break;
            }
            String next = it.next();
            if (next != null && next.equalsIgnoreCase(strTrim)) {
                z = true;
                break;
            }
        }
        bindResult.landed = z;
        bindResult.ok = z;
        if (!z) {
            bindResult.msg = "服务端返回 code 0，但没有生成匹配的 active 记录";
        }
        Logx.i("dev", "真实绑定结果 code=" + bindResult.code + " landed=" + bindResult.landed + " active=" + bindResult.activeCount + " activeUuid=" + bindResult.activeUuid);
        return bindResult;
    }
}
