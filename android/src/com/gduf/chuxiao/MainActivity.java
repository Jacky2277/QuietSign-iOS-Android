package com.gduf.chuxiao;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.android.tools.r8.annotations.LambdaMethod;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    static final String BASE = "https://ygj.gduf.edu.cn";
    static final int GREEN = -8865726;
    static final int REQ_LOGIN = 21;
    static final String UA = "Mozilla/5.0 (iPhone; CPU iPhone OS 18_7 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15E148 yiban_iOS/5.2.5(5104)";
    static final String VERSION = "7.1";
    int cBg;
    int cCard;
    int cCont;
    int cInk;
    int cLine;
    int cMuted;
    int cPrimary;
    int cSec;
    int cSub;
    Button changeBtn;
    CornerFrame corners;
    TextView countdownView;
    TextView deviceStatusSub;
    TextView deviceStatusTitle;
    Map<String, String> gh;
    TextView nameView;
    Button overdueBtn;
    TextView placeholder;
    ProgressBar progBar;
    ImageView qrView;
    Button refreshBtn;
    LinearLayout root;
    ScrollView scroll;
    TextView setupHint;
    Button signBtn;
    SharedPreferences sp;
    TextView stateChip;
    TextView statusView;
    TextView titleView;
    EditText tokenInput;
    final Handler ui = new Handler(Looper.getMainLooper());
    volatile long endAt = 0;
    volatile boolean lastInbound = false;
    final Map<String, String> cookies = new HashMap();
    String studentID = "";
    String outSchoolID = "";
    String recType = "出";
    String lastName = "";
    String lastStart = "";
    String lastEnd = "";
    volatile boolean busy = false;
    volatile int gen = 0;
    volatile long nextRefreshAt = 0;
    boolean night = false;
    YgjClient.DeviceStatus lastStatus = null;

    /* JADX INFO: renamed from: com.gduf.chuxiao.MainActivity$25, reason: invalid class name */
    /* JADX INFO: compiled from: D8$$SyntheticClass */
    @LambdaMethod(holder = "Lcom/gduf/chuxiao/MainActivity;", method = "openGithub", proto = "()V")
    public final /* synthetic */ class AnonymousClass25 implements Runnable {
        public /* synthetic */ AnonymousClass25() {
        }

        @Override // java.lang.Runnable
        public final void run() {
            MainActivity.this.openGithub();
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i != REQ_LOGIN) {
            return;
        }
        if (i2 != -1 || intent == null) {
            if (this.setupHint != null) {
                this.setupHint.setText("已取消易班登录");
                return;
            }
            return;
        }
        String stringExtra = intent.getStringExtra("token");
        String stringExtra2 = intent.getStringExtra("verify");
        if (stringExtra == null || stringExtra.trim().isEmpty()) {
            if (this.setupHint != null) {
                this.setupHint.setText("没有拿到登录 token。可以重试一次，或用下方的粘贴 token 方式。");
            }
        } else {
            this.sp.edit().putString("userToken", stringExtra.trim()).apply();
            if (stringExtra2 != null && !stringExtra2.isEmpty()) {
                this.sp.edit().putString("verifyOnce", stringExtra2).apply();
            }
            showQR(false);
        }
    }

    void applyTheme() {
        this.night = (getResources().getConfiguration().uiMode & 48) == 32;
        if (this.night) {
            this.cBg = -15723752;
            this.cCard = -14933719;
            this.cInk = -1512206;
            this.cSub = -7431768;
            this.cSec = -6905166;
            this.cPrimary = -11696385;
            this.cCont = -14800316;
            this.cLine = -14012360;
            this.cMuted = -9537402;
            return;
        }
        this.cBg = -722948;
        this.cCard = -1;
        this.cInk = -15065821;
        this.cSub = -8747884;
        this.cSec = -10785920;
        this.cPrimary = -13669377;
        this.cCont = -1511425;
        this.cLine = -1314569;
        this.cMuted = -5721408;
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        applyTheme();
        if (this.root != null) {
            this.root.setBackgroundColor(this.cBg);
        }
        if (!token().isEmpty()) {
            showQR(false);
        } else {
            showSetup(false);
        }
    }

    static class Resp {
        int code;
        String body = "";
        String location = null;

        Resp() {
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.sp = getSharedPreferences("cfg", 0);
        Logx.init(this);
        Logx.i("app", "首页启动 v7.1 · " + Build.MANUFACTURER + ":" + Build.MODEL + " · Android " + Build.VERSION.RELEASE);
        applyTheme();
        try {
            getWindow().setStatusBarColor(this.cBg);
            getWindow().getDecorView().setSystemUiVisibility(this.night ? 0 : 8192);
        } catch (Exception e) {
        }
        this.root = new LinearLayout(this);
        this.root.setOrientation(1);
        this.root.setBackgroundColor(this.cBg);
        this.scroll = new ScrollView(this);
        this.scroll.addView(this.root, new ViewGroup.LayoutParams(-1, -2));
        this.scroll.setBackgroundColor(this.cBg);
        setContentView(this.scroll);
        if (!token().isEmpty()) {
            showQR(false);
        } else {
            showSetup(false);
        }
    }

    String token() {
        return this.sp.getString("userToken", "");
    }

    static String clean(String str) {
        return str == null ? "" : str.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
    }

    int dp(float f) {
        return (int) TypedValue.applyDimension(1, f, getResources().getDisplayMetrics());
    }

    TextView tv(String str, float f, int i, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        if (z) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        textView.setLineSpacing(dp(4.0f), 1.0f);
        return textView;
    }

    Button btn(String str, int i) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextSize(16.0f);
        button.setTextColor(-1);
        button.setBackgroundColor(i);
        return button;
    }

    GradientDrawable bg(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(f));
        return gradientDrawable;
    }

    Button pill(String str, int i, float f, float f2) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextSize(f2);
        button.setTextColor(-1);
        button.setAllCaps(false);
        button.setBackground(bg(i, f));
        try {
            button.setStateListAnimator(null);
            button.setElevation(0.0f);
        } catch (Throwable th) {
        }
        return button;
    }

    void clearRoot() {
        this.root.removeAllViews();
    }

    static class CornerFrame extends View {
        float inset;
        float len;
        final Paint p;

        CornerFrame(Context context, int i) {
            super(context);
            this.p = new Paint(1);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setColor(i);
            float f = context.getResources().getDisplayMetrics().density;
            this.p.setStrokeWidth(2.5f * f);
            this.inset = 10.0f * f;
            this.len = f * 22.0f;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float f = this.inset;
            float f2 = this.len;
            float strokeWidth = this.p.getStrokeWidth() / 2.0f;
            float width = getWidth();
            float height = getHeight();
            float f3 = f + strokeWidth;
            float f4 = f + f2;
            canvas.drawLine(f, f3, f4, f3, this.p);
            canvas.drawLine(f3, f, f3, f4, this.p);
            float f5 = width - f;
            float f6 = f5 - f2;
            canvas.drawLine(f6, f3, f5, f3, this.p);
            float f7 = f5 - strokeWidth;
            canvas.drawLine(f7, f, f7, f4, this.p);
            float f8 = height - f;
            float f9 = f8 - strokeWidth;
            canvas.drawLine(f, f9, f4, f9, this.p);
            float f10 = f8 - f2;
            canvas.drawLine(f3, f10, f3, f8, this.p);
            canvas.drawLine(f6, f9, f5, f9, this.p);
            canvas.drawLine(f7, f10, f7, f8, this.p);
        }
    }

    LinearLayout card() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawableBg = bg(this.cCard, 24.0f);
        gradientDrawableBg.setStroke(dp(1.0f), this.cLine);
        linearLayout.setBackground(gradientDrawableBg);
        return linearLayout;
    }

    LinearLayout appBar() {
        String str;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(tv("静签", 21.0f, this.cInk, true));
        if (this.studentID.isEmpty()) {
            str = "广东金融学院";
        } else {
            str = "广东金融学院 · " + this.studentID;
        }
        TextView textViewTv = tv(str, 11.0f, this.cSub, false);
        textViewTv.setPadding(0, dp(2.0f), 0, 0);
        linearLayout2.addView(textViewTv);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewTv2 = tv("运行日志", 13.0f, this.cSub, false);
        textViewTv2.setPadding(dp(10.0f), dp(8.0f), dp(8.0f), dp(8.0f));
        textViewTv2.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m13lambda$appBar$0$comgdufchuxiaoMainActivity(view);
            }
        });
        linearLayout.addView(textViewTv2);
        TextView textViewTv3 = tv("···", 20.0f, this.cSub, false);
        textViewTv3.setPadding(dp(16.0f), dp(6.0f), dp(6.0f), dp(6.0f));
        textViewTv3.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m14lambda$appBar$1$comgdufchuxiaoMainActivity(view);
            }
        });
        linearLayout.addView(textViewTv3);
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$appBar$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m13lambda$appBar$0$comgdufchuxiaoMainActivity(View view) {
        openLogs();
    }

    /* JADX INFO: renamed from: lambda$appBar$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m14lambda$appBar$1$comgdufchuxiaoMainActivity(View view) {
        showAbout();
    }

    void openLogs() {
        Intent intent = new Intent(this, (Class<?>) LogActivity.class);
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(0, R.anim.slide_up_in, R.anim.stay);
        }
        startActivity(intent);
        if (Build.VERSION.SDK_INT < 34) {
            overridePendingTransition(R.anim.slide_up_in, R.anim.stay);
        }
    }

    TextView sectionHead(String str) {
        TextView textViewTv = tv(str, 13.0f, this.cSec, false);
        textViewTv.setPadding(0, dp(20.0f), 0, dp(8.0f));
        return textViewTv;
    }

    Button chipBtn(String str) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextSize(13.0f);
        button.setAllCaps(false);
        button.setTextColor(this.cPrimary);
        button.setBackground(bg(this.cCont, 24.0f));
        button.setPadding(0, 0, 0, 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        try {
            button.setStateListAnimator(null);
            button.setElevation(0.0f);
        } catch (Throwable th) {
        }
        return button;
    }

    LinearLayout listRow(String str, boolean z, String str2, String str3, final Runnable runnable) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(0, dp(12.0f), 0, dp(12.0f));
        TextView textViewTv = tv(str, 15.0f, z ? -1 : this.cPrimary, true);
        textViewTv.setGravity(17);
        textViewTv.setBackground(bg(z ? this.cPrimary : this.cCont, 12.0f));
        linearLayout.addView(textViewTv, new LinearLayout.LayoutParams(dp(40.0f), dp(40.0f)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(12.0f), 0, dp(8.0f), 0);
        linearLayout2.addView(tv(str2, 15.0f, this.cInk, true));
        TextView textViewTv2 = tv(str3, 11.0f, this.cSub, false);
        textViewTv2.setPadding(0, dp(2.0f), 0, 0);
        linearLayout2.addView(textViewTv2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(tv("›", 18.0f, this.cMuted, false));
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                runnable.run();
            }
        });
        return linearLayout;
    }

    void aboutCard(LinearLayout linearLayout) {
        TextView textViewTv = tv("关于作者", 13.0f, this.cSec, false);
        textViewTv.setPadding(0, dp(26.0f), 0, dp(8.0f));
        linearLayout.addView(textViewTv);
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setPadding(dp(18.0f), dp(4.0f), dp(18.0f), dp(4.0f));
        linearLayoutCard.addView(listRow("J", true, "Jacky2277", "静签作者 · 广东金融学院", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.24
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.showAbout();
            }
        }));
        View view = new View(this);
        view.setBackgroundColor(this.cLine);
        linearLayoutCard.addView(view, new LinearLayout.LayoutParams(-1, dp(1.0f)));
        linearLayoutCard.addView(listRow("↗", false, "github.com/Jacky2277", "GitHub 主页 · 源码与更新", new AnonymousClass25()));
        View view2 = new View(this);
        view2.setBackgroundColor(this.cLine);
        linearLayoutCard.addView(view2, new LinearLayout.LayoutParams(-1, dp(1.0f)));
        linearLayoutCard.addView(listRow("!", false, "注意事项", "官方易班 Bug · 5.1.8 必读", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.26
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.showNotesDialog();
            }
        }));
        linearLayout.addView(linearLayoutCard, new LinearLayout.LayoutParams(-1, -2));
    }

    void bottomNote(LinearLayout linearLayout) {
        TextView textViewTv = tv("静签 v7.1 · 仅供技术交流", 11.0f, this.cMuted, false);
        textViewTv.setGravity(17);
        textViewTv.setPadding(0, dp(26.0f), 0, dp(2.0f));
        linearLayout.addView(textViewTv);
        TextView textViewTv2 = tv("github.com/Jacky2277", 11.0f, this.cMuted, false);
        textViewTv2.setGravity(17);
        textViewTv2.setPadding(0, dp(2.0f), 0, dp(10.0f));
        linearLayout.addView(textViewTv2);
    }

    void showAbout() {
        m3Dialog("关于静签", "静签 v7.1\n\n作者：Jacky2277\nGitHub：github.com/Jacky2277\n\n仅供技术交流，请勿用于违规用途。\n所有 token 只保存在本机，不会上传。", "打开 GitHub", new AnonymousClass25(), "关闭", null);
    }

    void showNotesDialog() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(20.0f), dp(24.0f), dp(20.0f), dp(24.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(bg(this.cCard, 24.0f));
        linearLayout2.setPadding(dp(22.0f), dp(20.0f), dp(22.0f), dp(16.0f));
        linearLayout2.addView(tv("注意事项", 20.0f, this.cInk, true));
        TextView textViewTv = tv("【重要】由于易班/易广金官方存在诸多 Bug，作者不再为其兜底。若你希望获得更稳定的体验，避免用完静签回到官方易广金时出现“设备已经被绑定，需要联系导员解绑”等问题，请按以下步骤操作：\n1. 前往本项目 GitHub 获取易班 5.1.8：github.com/Jacky2277/QuietSign-iOS-Android（若仓库暂未提供，请联系作者）。\n2. 若当前版本高于 5.1.8，需先卸载再安装；若低于 5.1.8，则无需理会这段文字。\n3. 登录易班，再登录易广金，绑定你当前的设备。\n4. 后续使用中不要再更新易班。\n5. 绑定设备后，再返回静签使用。", 13.0f, -7714048, false);
        textViewTv.setBackground(bg(-3104, 14.0f));
        textViewTv.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        textViewTv.setLineSpacing(dp(5.0f), 1.05f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(12.0f);
        linearLayout2.addView(textViewTv, layoutParams);
        TextView textViewTv2 = tv("active 指账号当前有效的设备绑定记录。静签只做辅助，不修改官方绑定。\n\n一、设备状态\n・本机已落库：签到、出校码正常，静签不写设备表。\n・账号已落库、本机未绑定：说明你的易广金绑定的不是当前设备。静签借用账号已有 active 身份生成出校码；在当前设备上，官方易班/易广金会提示“设备不一致”。\n・0 active：签到可用；出校码需要一次临时校验，只接受 UUID >36 位，不写设备表。UUID ≤36 位不会自动绑定，需真实绑定或官方绑定（基本不会出现这种情况）。\n\n二、绑定与解绑\n・正常签到/出码不会新增绑定，也不会产生解绑申请。\n・“真实绑定”只在 0 active、无 pending、UUID ≤36 且你确认后写入；不要反复点击。\n\n三、出校码\n・二维码约 60 秒有效，生成后尽快使用。\n・0 active 临时校验后仍提示“无效设备”，说明服务端未认这次会话，不会新增绑定。\n・若生成前后设备记录条数（rows）增加，立即停止并反馈日志。\n\n四、账号与隐私\n・只登录自己的易班账号，不代签、不共享 token/密码。\n・token 只保存在本机，不上传第三方；日志可能含学号/机型，不要公开发布。有问题请联系作者，或在 GitHub 提 Issue。\n\n五、官方易班\n・官方较新版本（如 5.2.5）的 64 位 UUID 可能仍弹绑定提示；点“是”后以官方考勤/出校为准。\n\n六、使用边界\n・仅供技术交流，请遵守学校考勤规定。", 13.0f, this.cSub, false);
        textViewTv2.setLineSpacing(dp(6.0f), 1.05f);
        textViewTv2.setPadding(0, dp(12.0f), 0, 0);
        linearLayout2.addView(textViewTv2);
        Button buttonChipBtn = chipBtn("知道了");
        buttonChipBtn.setTextSize(14.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, dp(44.0f));
        layoutParams2.gravity = 8388613;
        layoutParams2.topMargin = dp(14.0f);
        linearLayout2.addView(buttonChipBtn, layoutParams2);
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                dialog.dismiss();
            }
        });
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout2);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        int i = (int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.92d);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setWindowAnimations(0);
            window.setLayout(i, Math.min((int) (((double) getResources().getDisplayMetrics().heightPixels) * 0.9d), dp(680.0f)));
        }
        dialog.show();
    }

    void openGithub() {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://github.com/Jacky2277")));
        } catch (Exception e) {
            Toast.makeText(this, "没有可用的浏览器", 0).show();
        }
    }

    void m3Dialog(String str, String str2, String str3, final Runnable runnable, String str4, final Runnable runnable2) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(20.0f), dp(24.0f), dp(20.0f), dp(24.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(bg(this.cCard, 24.0f));
        linearLayout2.setPadding(dp(22.0f), dp(22.0f), dp(22.0f), dp(16.0f));
        linearLayout2.setElevation(dp(10.0f));
        linearLayout2.addView(tv(str, 20.0f, this.cInk, true));
        if (str2 != null && !str2.isEmpty()) {
            TextView textViewTv = tv(str2, 13.0f, this.cSub, false);
            textViewTv.setLineSpacing(dp(7.0f), 1.0f);
            textViewTv.setPadding(0, dp(10.0f), 0, 0);
            linearLayout2.addView(textViewTv);
        }
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(8388629);
        linearLayout3.setPadding(0, dp(18.0f), 0, 0);
        if (str4 != null) {
            Button buttonChipBtn = chipBtn(str4);
            buttonChipBtn.setTextSize(14.0f);
            buttonChipBtn.setPadding(dp(16.0f), 0, dp(16.0f), 0);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, dp(44.0f));
            layoutParams.rightMargin = dp(10.0f);
            linearLayout3.addView(buttonChipBtn, layoutParams);
            buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.27
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.lambda$m3Dialog$0(dialog, runnable2, view);
                }
            });
        }
        if (str3 != null) {
            Button buttonPill = pill(str3, this.cPrimary, 24.0f, 14.0f);
            buttonPill.setPadding(dp(18.0f), 0, dp(18.0f), 0);
            linearLayout3.addView(buttonPill, new LinearLayout.LayoutParams(-2, dp(48.0f)));
            buttonPill.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.28
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.lambda$m3Dialog$1(dialog, runnable, view);
                }
            });
        }
        linearLayout2.addView(linearLayout3);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        int i = (int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.88d);
        linearLayout.measure(View.MeasureSpec.makeMeasureSpec(i, 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setWindowAnimations(0);
            window.setLayout(i, Math.max(linearLayout.getMeasuredHeight(), dp(80.0f)));
        }
        dialog.show();
    }

    static /* synthetic */ void lambda$m3Dialog$0(Dialog dialog, Runnable runnable, View view) {
        dialog.dismiss();
        if (runnable != null) {
            runnable.run();
        }
    }

    static /* synthetic */ void lambda$m3Dialog$1(Dialog dialog, Runnable runnable, View view) {
        dialog.dismiss();
        if (runnable != null) {
            runnable.run();
        }
    }

    void showSetup(boolean z) {
        this.gen++;
        clearRoot();
        this.root.setBackgroundColor(this.cBg);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20.0f), dp(20.0f), dp(20.0f), dp(24.0f));
        this.root.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(appBar());
        linearLayout.addView(sectionHead("开始使用"));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setPadding(dp(18.0f), dp(16.0f), dp(18.0f), dp(16.0f));
        linearLayout.addView(linearLayoutCard, new LinearLayout.LayoutParams(-1, -2));
        linearLayoutCard.addView(tv("首次使用，填一次 token", 17.0f, this.cInk, true));
        TextView textViewTv = tv("token 只保存在本机，不会上传", 12.0f, this.cSub, false);
        textViewTv.setPadding(0, dp(4.0f), 0, dp(12.0f));
        linearLayoutCard.addView(textViewTv);
        TextView textViewTv2 = tv("1. 安装抓包工具（ProxyPin / Stream）\n2. 易班 App → 易广金 → 出入申报 → 常规出入\n3. 在 f.yiban.cn 的请求头里找到 loginToken（32 位）\n4. 粘贴到下面，点「开始使用」", 12.0f, this.cSub, false);
        textViewTv2.setLineSpacing(dp(6.0f), 1.0f);
        linearLayoutCard.addView(textViewTv2);
        this.tokenInput = new EditText(this);
        this.tokenInput.setHint("粘贴 32 位 loginToken");
        this.tokenInput.setTextSize(13.0f);
        this.tokenInput.setSingleLine(true);
        this.tokenInput.setTextColor(this.cInk);
        this.tokenInput.setHintTextColor(this.cSub);
        this.tokenInput.setBackground(bg(this.cCont, 14.0f));
        this.tokenInput.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
        this.tokenInput.setInputType(145);
        this.tokenInput.setTypeface(Typeface.MONOSPACE);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(52.0f));
        layoutParams.topMargin = dp(12.0f);
        linearLayoutCard.addView(this.tokenInput, layoutParams);
        Button buttonPill = pill("开始使用", this.cPrimary, 26.0f, 16.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, dp(50.0f));
        layoutParams2.topMargin = dp(12.0f);
        linearLayoutCard.addView(buttonPill, layoutParams2);
        buttonPill.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.42
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m43lambda$showSetup$0$comgdufchuxiaoMainActivity(view);
            }
        });
        Button buttonChipBtn = chipBtn("易班账号密码登录（不用抓包）");
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, dp(46.0f));
        layoutParams3.topMargin = dp(8.0f);
        linearLayoutCard.addView(buttonChipBtn, layoutParams3);
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.43
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m44lambda$showSetup$1$comgdufchuxiaoMainActivity(view);
            }
        });
        Button buttonChipBtn2 = chipBtn("一键读取本机 token（需 root）");
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, dp(46.0f));
        layoutParams4.topMargin = dp(8.0f);
        linearLayoutCard.addView(buttonChipBtn2, layoutParams4);
        buttonChipBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.44
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m45lambda$showSetup$2$comgdufchuxiaoMainActivity(view);
            }
        });
        Button buttonChipBtn3 = chipBtn("详细教程");
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, dp(44.0f));
        layoutParams5.topMargin = dp(8.0f);
        linearLayoutCard.addView(buttonChipBtn3, layoutParams5);
        buttonChipBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.45
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m46lambda$showSetup$3$comgdufchuxiaoMainActivity(view);
            }
        });
        this.setupHint = tv(z ? "token 已失效，请重新抓一次并粘贴" : "token 只保存在本机，不会上传", 12.0f, z ? -1750963 : this.cSub, false);
        this.setupHint.setPadding(dp(2.0f), dp(10.0f), dp(2.0f), 0);
        linearLayoutCard.addView(this.setupHint);
        if (!token().isEmpty()) {
            Button buttonChipBtn4 = chipBtn("返回凭证页");
            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, dp(44.0f));
            layoutParams6.topMargin = dp(12.0f);
            linearLayout.addView(buttonChipBtn4, layoutParams6);
            buttonChipBtn4.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.46
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m47lambda$showSetup$4$comgdufchuxiaoMainActivity(view);
                }
            });
        }
        bottomNote(linearLayout);
    }

    /* JADX INFO: renamed from: lambda$showSetup$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m43lambda$showSetup$0$comgdufchuxiaoMainActivity(View view) {
        saveToken();
    }

    /* JADX INFO: renamed from: lambda$showSetup$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m44lambda$showSetup$1$comgdufchuxiaoMainActivity(View view) {
        startActivityForResult(new Intent(this, (Class<?>) PwdLoginActivity.class), REQ_LOGIN);
    }

    /* JADX INFO: renamed from: lambda$showSetup$2$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m45lambda$showSetup$2$comgdufchuxiaoMainActivity(View view) {
        readRootToken();
    }

    /* JADX INFO: renamed from: lambda$showSetup$3$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m46lambda$showSetup$3$comgdufchuxiaoMainActivity(View view) {
        showDetail();
    }

    /* JADX INFO: renamed from: lambda$showSetup$4$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m47lambda$showSetup$4$comgdufchuxiaoMainActivity(View view) {
        showQR(false);
    }

    void showDetail() {
        m3Dialog("详细教程", "1. 安装 ProxyPin（应用商店搜索，或官网下载 apk）\n2. 打开 ProxyPin，点「开始抓包」；首次使用按提示安装 CA 证书（设置 → 安全 → 加密与凭据 → 安装证书 → CA 证书）\n3. 保持抓包，打开易班 App → 易广金 → 出入申报 → 常规出入，停在二维码页\n4. 回 ProxyPin 停止抓包，找到 f.yiban.cn 的请求（地址里带 iapp378946 或 iapp/index）\n5. 点开请求 → 请求头 → 找到 Cookie，复制 loginToken= 后面那 32 位字符（到分号为止，不要带空格）\n6. 粘贴到输入框，点「开始使用」\n\ntoken 只保存在本机，不会上传；失效时 App 会提示重新抓取。\n抓不到 f.yiban.cn：确认停在二维码页，清空记录后重抓一次。", "知道了", null, null, null);
    }

    void readRootToken() {
        this.setupHint.setText("正在扫描易班内存，请让易班保持已登录…");
        new Thread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.11
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m23lambda$readRootToken$0$comgdufchuxiaoMainActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$readRootToken$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m23lambda$readRootToken$0$comgdufchuxiaoMainActivity() {
        String string;
        String strFetch = null;
        try {
            string = null;
            strFetch = RootToken.fetch();
        } catch (Throwable th) {
            string = th.getMessage() == null ? th.toString() : th.getMessage();
        }
        final String fStrFetch = strFetch;
        final String fString = string;
        runOnUiThread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.29
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m24lambda$readRootToken$1$comgdufchuxiaoMainActivity(fStrFetch, fString);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$readRootToken$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m24lambda$readRootToken$1$comgdufchuxiaoMainActivity(final String str, String str2) {
        if (str != null) {
            this.tokenInput.setText(str);
            this.setupHint.setText("已读取到 token：" + str);
            m3Dialog("已读取到 loginToken", str + "\n\n复制下来可以保存/发给别人；点「继续」会自动填入并进入主界面。", "复制", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.20
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m25lambda$readRootToken$2$comgdufchuxiaoMainActivity(str);
                }
            }, "继续", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.21
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.saveToken();
                }
            });
            return;
        }
        this.setupHint.setText("读取失败：" + str2 + "（Magisk 授权弹窗要点允许）");
    }

    /* JADX INFO: renamed from: lambda$readRootToken$2$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m25lambda$readRootToken$2$comgdufchuxiaoMainActivity(String str) {
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("loginToken", str));
            Toast.makeText(this, "已复制到剪贴板", 0).show();
        }
        saveToken();
    }

    void saveToken() {
        String strTrim = this.tokenInput.getText().toString().trim();
        if (strTrim.length() < 32) {
            this.setupHint.setText("token 应该是 32 位十六进制字符，检查一下是否复制完整");
        } else {
            this.sp.edit().putString("userToken", strTrim).apply();
            showQR(false);
        }
    }

    void showQR(boolean z) {
        this.gen++;
        clearRoot();
        this.root.setBackgroundColor(this.cBg);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20.0f), dp(20.0f), dp(20.0f), dp(24.0f));
        this.root.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(appBar());
        deviceStatusCard(linearLayout);
        linearLayout.addView(sectionHead("我的凭证"));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setPadding(dp(18.0f), dp(16.0f), dp(18.0f), dp(16.0f));
        linearLayout.addView(linearLayoutCard, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        this.titleView = tv("出校凭证", 17.0f, this.cInk, true);
        linearLayout2.addView(this.titleView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.stateChip = tv(z ? "已生成" : "待生成", 11.0f, this.cPrimary, true);
        this.stateChip.setBackground(bg(this.cCont, 13.0f));
        this.stateChip.setPadding(dp(10.0f), dp(5.0f), dp(10.0f), dp(5.0f));
        linearLayout2.addView(this.stateChip);
        linearLayoutCard.addView(linearLayout2);
        int iMin = Math.min(getResources().getDisplayMetrics().widthPixels - dp(120.0f), dp(260.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setGravity(1);
        linearLayout3.setPadding(0, dp(14.0f), 0, dp(4.0f));
        linearLayoutCard.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
        FrameLayout frameLayout = new FrameLayout(this);
        this.qrView = new ImageView(this);
        this.qrView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.qrView.setBackgroundColor(-1);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(iMin - dp(44.0f), iMin - dp(44.0f));
        layoutParams.gravity = 17;
        frameLayout.addView(this.qrView, layoutParams);
        this.corners = new CornerFrame(this, this.cPrimary);
        frameLayout.addView(this.corners, new FrameLayout.LayoutParams(iMin, iMin));
        this.placeholder = tv("点击下方按钮\n生成凭证", 15.0f, this.cSub, false);
        this.placeholder.setGravity(17);
        this.placeholder.setBackground(bg(this.cCont, 16.0f));
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(iMin - dp(44.0f), iMin - dp(44.0f));
        layoutParams2.gravity = 17;
        frameLayout.addView(this.placeholder, layoutParams2);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(iMin, iMin);
        layoutParams3.gravity = 1;
        linearLayout3.addView(frameLayout, layoutParams3);
        this.nameView = tv(z ? "正在加载…" : "还没有生成凭证", 13.0f, this.cSub, false);
        this.nameView.setGravity(17);
        this.nameView.setPadding(dp(4.0f), dp(10.0f), dp(4.0f), dp(2.0f));
        linearLayoutCard.addView(this.nameView);
        this.progBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        this.progBar.setIndeterminate(false);
        this.progBar.setMax(1000);
        this.progBar.setProgress(z ? 1000 : 0);
        try {
            this.progBar.setProgressTintList(ColorStateList.valueOf(this.cPrimary));
            this.progBar.setProgressBackgroundTintList(ColorStateList.valueOf(this.cLine));
        } catch (Exception e) {
        }
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, dp(6.0f));
        layoutParams4.topMargin = dp(10.0f);
        linearLayoutCard.addView(this.progBar, layoutParams4);
        this.countdownView = tv("", 11.0f, this.cSub, false);
        this.countdownView.setGravity(17);
        this.countdownView.setPadding(0, dp(8.0f), 0, dp(2.0f));
        linearLayoutCard.addView(this.countdownView);
        this.statusView = tv(z ? "正在生成…" : "点下方「生成凭证」生成二维码", 11.0f, this.cSub, false);
        this.statusView.setGravity(17);
        this.statusView.setPadding(dp(6.0f), dp(12.0f), dp(6.0f), dp(2.0f));
        linearLayout.addView(this.statusView);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        linearLayout4.setClipChildren(false);
        linearLayout4.setClipToPadding(false);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, dp(48.0f));
        layoutParams5.topMargin = dp(14.0f);
        linearLayout.addView(linearLayout4, layoutParams5);
        this.refreshBtn = pill(z ? "刷新凭证" : "生成凭证", this.cPrimary, 24.0f, 15.0f);
        linearLayout4.addView(this.refreshBtn, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        this.refreshBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.34
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m35lambda$showQR$0$comgdufchuxiaoMainActivity(view);
            }
        });
        linearLayout4.addView(new View(this), new LinearLayout.LayoutParams(dp(10.0f), 1));
        this.signBtn = pill("签到考勤", this.cPrimary, 24.0f, 15.0f);
        linearLayout4.addView(this.signBtn, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        this.signBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.35
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m36lambda$showQR$1$comgdufchuxiaoMainActivity(view);
            }
        });
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setClipChildren(false);
        linearLayout5.setClipToPadding(false);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, dp(48.0f));
        layoutParams6.topMargin = dp(8.0f);
        linearLayout.addView(linearLayout5, layoutParams6);
        this.overdueBtn = chipBtn("跨天返校");
        linearLayout5.addView(this.overdueBtn, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        this.overdueBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.36
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m37lambda$showQR$2$comgdufchuxiaoMainActivity(view);
            }
        });
        linearLayout5.addView(new View(this), new LinearLayout.LayoutParams(dp(10.0f), 1));
        this.changeBtn = chipBtn("更换 token");
        linearLayout5.addView(this.changeBtn, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        this.changeBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.37
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m38lambda$showQR$3$comgdufchuxiaoMainActivity(view);
            }
        });
        linearLayout5.addView(new View(this), new LinearLayout.LayoutParams(dp(10.0f), 1));
        Button buttonChipBtn = chipBtn("设备状态");
        linearLayout5.addView(buttonChipBtn, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.38
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m39lambda$showQR$4$comgdufchuxiaoMainActivity(view);
            }
        });
        aboutCard(linearLayout);
        bottomNote(linearLayout);
        ImageView imageView = this.qrView;
        if (z) {
            imageView.setVisibility(0);
            this.placeholder.setVisibility(8);
            refresh();
        } else {
            imageView.setVisibility(8);
            this.placeholder.setVisibility(0);
        }
    }

    /* JADX INFO: renamed from: lambda$showQR$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m35lambda$showQR$0$comgdufchuxiaoMainActivity(View view) {
        refresh();
    }

    /* JADX INFO: renamed from: lambda$showQR$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m36lambda$showQR$1$comgdufchuxiaoMainActivity(View view) {
        Intent intent = new Intent(this, (Class<?>) SignActivity.class);
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(0, R.anim.slide_up_in, R.anim.stay);
        }
        startActivity(intent);
        if (Build.VERSION.SDK_INT < 34) {
            overridePendingTransition(R.anim.slide_up_in, R.anim.stay);
        }
    }

    /* JADX INFO: renamed from: lambda$showQR$2$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m37lambda$showQR$2$comgdufchuxiaoMainActivity(View view) {
        doOverdue();
    }

    /* JADX INFO: renamed from: lambda$showQR$3$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m38lambda$showQR$3$comgdufchuxiaoMainActivity(View view) {
        confirmChangeToken();
    }

    /* JADX INFO: renamed from: lambda$showQR$4$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m39lambda$showQR$4$comgdufchuxiaoMainActivity(View view) {
        showDeviceStatusDetail();
    }

    void confirmChangeToken() {
        m3Dialog("更换 token", "更换 token 会回到填写页，已保存的 token 不会丢。", "更换", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.4
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m15lambda$confirmChangeToken$0$comgdufchuxiaoMainActivity();
            }
        }, "取消", null);
    }

    /* JADX INFO: renamed from: lambda$confirmChangeToken$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m15lambda$confirmChangeToken$0$comgdufchuxiaoMainActivity() {
        showSetup(false);
    }

    void deviceStatusCard(LinearLayout linearLayout) {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(14.0f)));
        linearLayout.addView(view);
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setPadding(dp(18.0f), dp(14.0f), dp(18.0f), dp(14.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        this.deviceStatusTitle = tv("设备状态", 15.0f, this.cInk, true);
        this.deviceStatusSub = tv("正在读取…", 11.0f, this.cSub, false);
        this.deviceStatusSub.setPadding(0, dp(3.0f), 0, 0);
        linearLayout3.addView(this.deviceStatusTitle);
        linearLayout3.addView(this.deviceStatusSub);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonChipBtn = chipBtn("详情");
        buttonChipBtn.setTextSize(12.0f);
        linearLayout2.addView(buttonChipBtn, new LinearLayout.LayoutParams(-2, dp(36.0f)));
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.30
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MainActivity.this.m16lambda$deviceStatusCard$0$comgdufchuxiaoMainActivity(view2);
            }
        });
        linearLayoutCard.addView(linearLayout2);
        TextView textViewTv = tv("重要：官方易班存在已知 Bug，建议按「注意事项」使用易班5.1.8版本并先完成绑定。", 11.0f, this.night ? -18325 : -6665472, false);
        textViewTv.setPadding(0, dp(8.0f), 0, 0);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.31
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MainActivity.this.m17lambda$deviceStatusCard$1$comgdufchuxiaoMainActivity(view2);
            }
        });
        linearLayoutCard.addView(textViewTv);
        linearLayout.addView(linearLayoutCard, new LinearLayout.LayoutParams(-1, -2));
        View view2 = new View(this);
        view2.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(10.0f)));
        linearLayout.addView(view2);
        refreshDeviceStatus();
    }

    /* JADX INFO: renamed from: lambda$deviceStatusCard$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m16lambda$deviceStatusCard$0$comgdufchuxiaoMainActivity(View view) {
        showDeviceStatusDetail();
    }

    /* JADX INFO: renamed from: lambda$deviceStatusCard$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m17lambda$deviceStatusCard$1$comgdufchuxiaoMainActivity(View view) {
        showNotesDialog();
    }

    void refreshDeviceStatus() {
        if (this.deviceStatusTitle == null) {
            return;
        }
        final String str = token();
        if (str.isEmpty()) {
            this.lastStatus = null;
            this.deviceStatusTitle.setText("设备状态");
            this.deviceStatusSub.setText("未登录，填入 token 后自动识别");
        } else {
            this.lastStatus = null;
            this.deviceStatusTitle.setText("设备状态 · 读取中…");
            this.deviceStatusSub.setText("只读，不会写绑定表");
            new Thread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.12
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m29lambda$refreshDeviceStatus$0$comgdufchuxiaoMainActivity(str);
                }
            }).start();
        }
    }

    /* JADX INFO: renamed from: lambda$refreshDeviceStatus$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m29lambda$refreshDeviceStatus$0$comgdufchuxiaoMainActivity(final String str) {
        YgjClient.DeviceStatus statusOnly;
        try {
            statusOnly = new YgjClient().readStatusOnly(str);
        } catch (Throwable th) {
            YgjClient.DeviceStatus deviceStatus = new YgjClient.DeviceStatus();
            deviceStatus.error = th.getMessage() == null ? th.toString() : th.getMessage();
            statusOnly = deviceStatus;
        }
        final YgjClient.DeviceStatus fStatusOnly = statusOnly;
        runOnUiThread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.5
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m30lambda$refreshDeviceStatus$1$comgdufchuxiaoMainActivity(str, fStatusOnly);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$refreshDeviceStatus$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m30lambda$refreshDeviceStatus$1$comgdufchuxiaoMainActivity(String str, YgjClient.DeviceStatus deviceStatus) {
        if (str.equals(token())) {
            this.lastStatus = deviceStatus;
            updateDeviceStatusCard(deviceStatus);
        }
    }

    void updateDeviceStatusCard(YgjClient.DeviceStatus deviceStatus) {
        String str;
        String str2;
        if (this.deviceStatusTitle == null) {
            return;
        }
        if (deviceStatus == null || (deviceStatus.error != null && !deviceStatus.error.isEmpty())) {
            this.deviceStatusTitle.setText("设备状态 · 读取失败");
            this.deviceStatusSub.setText("静签已用伪绑定模式，签到/出校不受影响");
            return;
        }
        if (deviceStatus.pendingCount > 0) {
            str = "有 " + deviceStatus.pendingCount + " 条解绑申请；静签只读签到，禁止写入";
            str2 = "解绑待审批";
        } else if (deviceStatus.activeCount == 0) {
            str2 = "本机未落库";
            str = "账号 0 active；出校码需一次临时校验（仅 >36 位 UUID），签到不受影响";
        } else {
            if (deviceStatus.isBoundThisDevice(YgjClient.deviceModel())) {
                String str3 = "绑定 " + (deviceStatus.activeModel.isEmpty() ? "（未知）" : deviceStatus.activeModel) + " · UUID " + maskUuid(deviceStatus.activeUuid) + "（" + (deviceStatus.activeUuid == null ? 0 : deviceStatus.activeUuid.length()) + " 位）";
                str = deviceStatus.uuidTooLong() ? str3 + " · UUID 超长" : str3;
                str2 = "本机已落库";
            } else {
                str = "绑定的是 " + (deviceStatus.activeModel.isEmpty() ? "（未知）" : deviceStatus.activeModel) + "；静签伪绑定，官方易班在本机可能显示设备不一致";
                str2 = "账号已落库，本机未绑定";
            }
        }
        this.deviceStatusTitle.setText("设备状态 · " + str2);
        this.deviceStatusSub.setText(str);
    }

    String deviceStatusText(YgjClient.DeviceStatus deviceStatus) {
        if (deviceStatus == null) {
            return "还没有读取设备状态。点“刷新”读取。";
        }
        if (deviceStatus.error != null && !deviceStatus.error.isEmpty()) {
            return "读取失败：" + deviceStatus.error + "\n静签已使用伪绑定模式，签到/出校不受影响。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("记录 ").append(deviceStatus.rows).append(" 条 · active ").append(deviceStatus.activeCount).append(" · pending ").append(deviceStatus.pendingCount).append("\n\n");
        if (deviceStatus.pendingCount > 0) {
            sb.append("有解绑申请待审批。审批前禁止写入新绑定。\n\n");
        }
        if (deviceStatus.activeCount == 0) {
            sb.append("账号未落库（0 active）。\n").append("签到可用；出校码需要一次临时校验，只接受 >36 位官方 UUID。\n").append("临时校验不写入设备表；≤36 位请用真实绑定或官方绑定。\n").append("官方易班仍会弹绑定提示。\n");
        } else if (deviceStatus.isBoundThisDevice(YgjClient.deviceModel())) {
            sb.append("本机已落库。\n").append("绑定设备：").append(deviceStatus.activeModel).append("\n").append("UUID：").append(maskUuid(deviceStatus.activeUuid)).append("（").append(deviceStatus.activeUuid == null ? 0 : deviceStatus.activeUuid.length()).append(" 位）\n").append("静签只读签到，不会修改设备表。\n");
            if (deviceStatus.uuidTooLong()) {
                sb.append("注意：UUID 超过 36 位。\n");
            }
        } else {
            sb.append("账号已落库，但绑定的是：").append(deviceStatus.activeModel).append("\n").append("本机：").append(YgjClient.deviceModel()).append("，未绑定。\n").append("静签使用伪绑定；官方易班在本机可能显示设备不一致，静签不处理。\n");
        }
        return sb.toString();
    }

    static String maskUuid(String str) {
        if (str == null || str.isEmpty()) {
            return "（无）";
        }
        if (str.length() <= 16) {
            return str;
        }
        return str.substring(0, 8) + "…" + str.substring(str.length() - 4);
    }

    void showDeviceStatusDetail() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(20.0f), dp(24.0f), dp(20.0f), dp(24.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(bg(this.cCard, 24.0f));
        linearLayout2.setPadding(dp(22.0f), dp(22.0f), dp(22.0f), dp(16.0f));
        linearLayout2.addView(tv("设备状态", 20.0f, this.cInk, true));
        TextView textViewTv = tv(deviceStatusText(this.lastStatus), 13.0f, this.cSub, false);
        textViewTv.setLineSpacing(dp(6.0f), 1.0f);
        textViewTv.setPadding(0, dp(10.0f), 0, 0);
        linearLayout2.addView(textViewTv);
        TextView textViewTv2 = tv("本机：" + YgjClient.deviceModel() + " · Android " + Build.VERSION.RELEASE + " · 易班 " + (installedYibanVersion().isEmpty() ? "未安装/未知" : installedYibanVersion()), 12.0f, this.cSub, false);
        textViewTv2.setLineSpacing(dp(4.0f), 1.0f);
        textViewTv2.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(textViewTv2);
        TextView textViewTv3 = tv("静签正常签到/出校不依赖设备绑定；真实绑定只在主动确认时写入。", 12.0f, this.cSub, false);
        textViewTv3.setLineSpacing(dp(4.0f), 1.0f);
        textViewTv3.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(textViewTv3);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(8388629);
        linearLayout3.setPadding(0, dp(16.0f), 0, 0);
        Button buttonChipBtn = chipBtn("关闭");
        buttonChipBtn.setTextSize(14.0f);
        linearLayout3.addView(buttonChipBtn, new LinearLayout.LayoutParams(-2, dp(44.0f)));
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                dialog.dismiss();
            }
        });
        Button buttonChipBtn2 = chipBtn("刷新");
        buttonChipBtn2.setTextSize(14.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, dp(44.0f));
        layoutParams.leftMargin = dp(10.0f);
        linearLayout3.addView(buttonChipBtn2, layoutParams);
        buttonChipBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.18
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m33lambda$showDeviceStatusDetail$1$comgdufchuxiaoMainActivity(dialog, view);
            }
        });
        if (this.lastStatus != null && this.lastStatus.activeCount == 0 && this.lastStatus.pendingCount == 0) {
            Button buttonPill = pill("尝试真实绑定", this.cPrimary, 24.0f, 14.0f);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, dp(48.0f));
            layoutParams2.leftMargin = dp(10.0f);
            linearLayout3.addView(buttonPill, layoutParams2);
            buttonPill.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.19
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m34lambda$showDeviceStatusDetail$2$comgdufchuxiaoMainActivity(dialog, view);
                }
            });
        }
        linearLayout2.addView(linearLayout3);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        int i = (int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.9d);
        linearLayout.measure(View.MeasureSpec.makeMeasureSpec(i, 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setWindowAnimations(0);
            window.setLayout(i, Math.min(linearLayout.getMeasuredHeight(), (int) (((double) getResources().getDisplayMetrics().heightPixels) * 0.9d)));
        }
        dialog.show();
    }

    /* JADX INFO: renamed from: lambda$showDeviceStatusDetail$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m33lambda$showDeviceStatusDetail$1$comgdufchuxiaoMainActivity(Dialog dialog, View view) {
        dialog.dismiss();
        refreshDeviceStatus();
        Toast.makeText(this, "正在刷新设备状态…", 0).show();
    }

    /* JADX INFO: renamed from: lambda$showDeviceStatusDetail$2$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m34lambda$showDeviceStatusDetail$2$comgdufchuxiaoMainActivity(Dialog dialog, View view) {
        dialog.dismiss();
        showRealBindDialog();
    }

    EditText bindInput(LinearLayout linearLayout, String str, String str2, String str3) {
        TextView textViewTv = tv(str, 12.0f, this.cSub, false);
        textViewTv.setPadding(0, dp(10.0f), 0, dp(4.0f));
        linearLayout.addView(textViewTv);
        EditText editText = new EditText(this);
        if (str2 == null) {
            str2 = "";
        }
        editText.setText(str2);
        editText.setHint(str3);
        editText.setSingleLine(true);
        editText.setTextSize(13.0f);
        editText.setTextColor(this.cInk);
        editText.setHintTextColor(this.cSub);
        editText.setTypeface(Typeface.MONOSPACE);
        editText.setInputType(524289);
        editText.setBackground(bg(this.cCont, 14.0f));
        editText.setPadding(dp(14.0f), dp(10.0f), dp(14.0f), dp(10.0f));
        linearLayout.addView(editText, new LinearLayout.LayoutParams(-1, dp(48.0f)));
        return editText;
    }

    void showTempQrDialog() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(20.0f), dp(20.0f), dp(20.0f), dp(20.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(bg(this.cCard, 24.0f));
        linearLayout2.setPadding(dp(22.0f), dp(20.0f), dp(22.0f), dp(16.0f));
        linearLayout2.addView(tv("临时校验出校码（不写设备表）", 19.0f, this.cInk, true));
        TextView textViewTv = tv("当前账号 0 active。出校码接口要求一次设备校验；这次只建立临时会话，不新增绑定记录。UUID 必须用本机官方易班只读页读取，且必须超过 36 位。", 12.0f, this.cSub, false);
        textViewTv.setLineSpacing(dp(4.0f), 1.0f);
        textViewTv.setPadding(0, dp(6.0f), 0, 0);
        linearLayout2.addView(textViewTv);
        TextView textViewTv2 = tv("本机：" + YgjClient.deviceModel() + " · Android " + Build.VERSION.RELEASE + " · 易班 " + (installedYibanVersion().isEmpty() ? "未安装/未知" : installedYibanVersion()), 12.0f, this.cSub, false);
        textViewTv2.setLineSpacing(dp(4.0f), 1.0f);
        textViewTv2.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(textViewTv2);
        final EditText editTextBindInput = bindInput(linearLayout2, "官方 UUID（必须 >36 位）", "", "从本机易班只读页读取，例如 64 位");
        final TextView textViewTv3 = tv("", 12.0f, -5036514, false);
        textViewTv3.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(textViewTv3);
        Button buttonChipBtn = chipBtn("如何获取官方 UUID");
        buttonChipBtn.setTextSize(12.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, dp(38.0f));
        layoutParams.topMargin = dp(8.0f);
        linearLayout2.addView(buttonChipBtn, layoutParams);
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.48
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m48lambda$showTempQrDialog$0$comgdufchuxiaoMainActivity(view);
            }
        });
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(8388629);
        linearLayout3.setPadding(0, dp(14.0f), 0, 0);
        Button buttonChipBtn2 = chipBtn("取消");
        buttonChipBtn2.setTextSize(14.0f);
        linearLayout3.addView(buttonChipBtn2, new LinearLayout.LayoutParams(-2, dp(44.0f)));
        buttonChipBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.49
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                dialog.dismiss();
            }
        });
        Button buttonPill = pill("开始校验", this.cPrimary, 24.0f, 14.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, dp(48.0f));
        layoutParams2.leftMargin = dp(10.0f);
        linearLayout3.addView(buttonPill, layoutParams2);
        buttonPill.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.50
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m49lambda$showTempQrDialog$2$comgdufchuxiaoMainActivity(editTextBindInput, textViewTv3, dialog, view);
            }
        });
        linearLayout2.addView(linearLayout3);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout2);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        int i = (int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.92d);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setWindowAnimations(0);
            window.setLayout(i, Math.min((int) (((double) getResources().getDisplayMetrics().heightPixels) * 0.9d), dp(640.0f)));
        }
        dialog.show();
    }

    /* JADX INFO: renamed from: lambda$showTempQrDialog$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m48lambda$showTempQrDialog$0$comgdufchuxiaoMainActivity(View view) {
        showUuidHelpDialog();
    }

    /* JADX INFO: renamed from: lambda$showTempQrDialog$2$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m49lambda$showTempQrDialog$2$comgdufchuxiaoMainActivity(EditText editText, TextView textView, Dialog dialog, View view) {
        String strTrim = editText.getText().toString().trim();
        if (strTrim.length() <= 36) {
            textView.setText("临时校验只接受超过 36 位的 UUID；≤36 位会真实落库，已禁止");
        } else if (installedYibanVersion().isEmpty()) {
            textView.setText("读取不到易班版本，请先安装/打开官方易班");
        } else {
            dialog.dismiss();
            doTempCheck(strTrim);
        }
    }

    void doTempCheck(final String str) {
        Toast.makeText(this, "正在做临时设备校验…", 0).show();
        new Thread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.33
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m20lambda$doTempCheck$0$comgdufchuxiaoMainActivity(str);
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$doTempCheck$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m20lambda$doTempCheck$0$comgdufchuxiaoMainActivity(String str) {
        String str2 = str;
        YgjClient.TempResult tempResultTempCheckForQr;
        try {
            tempResultTempCheckForQr = new YgjClient().tempCheckForQr(token(), str2, YgjClient.deviceModel(), Build.VERSION.RELEASE, installedYibanVersion());
        } catch (Throwable th) {
            YgjClient.TempResult tempResult = new YgjClient.TempResult();
            tempResult.code = -99;
            tempResult.msg = th.getMessage() == null ? th.toString() : th.getMessage();
            tempResultTempCheckForQr = tempResult;
        }
        final YgjClient.TempResult fTempResult = tempResultTempCheckForQr;
        final String fStr2 = str2;
        runOnUiThread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.15
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m21lambda$doTempCheck$1$comgdufchuxiaoMainActivity(fTempResult, fStr2);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$doTempCheck$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m21lambda$doTempCheck$1$comgdufchuxiaoMainActivity(YgjClient.TempResult tempResult, String str) {
        String str2;
        String str3;
        if (tempResult.ok) {
            this.sp.edit().putString("officialUuid", str).putString("officialModel", YgjClient.deviceModel()).putString("officialSys", Build.VERSION.RELEASE).putString("officialApp", installedYibanVersion()).apply();
            refreshDeviceStatus();
            m3Dialog("临时校验完成", "未新增设备记录，设备表仍是 0 active。\nUUID：" + maskUuid(str) + "（" + str.length() + " 位）\n现在可以尝试生成出校码。若仍提示“无效设备”，说明服务端没有认这次会话，不会产生绑定，也不会影响官方使用。", "生成凭证", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.39
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.refresh();
                }
            }, "关闭", null);
            return;
        }
        if (tempResult.msg == null || tempResult.msg.isEmpty()) {
            str2 = "code=" + tempResult.code + " state=" + tempResult.state;
        } else {
            str2 = tempResult.msg;
        }
        if (!tempResult.landed) {
            str3 = str2;
        } else {
            str3 = "临时校验意外新增了设备记录（" + tempResult.rowsBefore + "→" + tempResult.rowsAfter + "），已停止。请不要继续使用这条路径，并把运行日志发给我。";
        }
        m3Dialog("临时校验未完成", str3, "知道了", null, null, null);
    }

    void showRealBindDialog() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(20.0f), dp(20.0f), dp(20.0f), dp(20.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(bg(this.cCard, 24.0f));
        linearLayout2.setPadding(dp(22.0f), dp(20.0f), dp(22.0f), dp(16.0f));
        linearLayout2.addView(tv("真实绑定（会写入易广金数据库）", 19.0f, this.cInk, true));
        TextView textViewTv = tv("只在当前这台手机上操作；UUID 必须来自本机易班只读页。超过 36 位服务端不落库，禁止写入。", 12.0f, this.cSub, false);
        textViewTv.setLineSpacing(dp(4.0f), 1.0f);
        textViewTv.setPadding(0, dp(6.0f), 0, 0);
        linearLayout2.addView(textViewTv);
        String strDeviceModel = YgjClient.deviceModel();
        String strInstalledYibanVersion = installedYibanVersion();
        final EditText editTextBindInput = bindInput(linearLayout2, "官方 UUID", "", "从本机易班只读页读取，1–36 位");
        final EditText editTextBindInput2 = bindInput(linearLayout2, "机型", strDeviceModel, "厂商:型号，例如 vivo:V2463A");
        final EditText editTextBindInput3 = bindInput(linearLayout2, "系统版本", Build.VERSION.RELEASE, "例如 16");
        final EditText editTextBindInput4 = bindInput(linearLayout2, "易班版本", strInstalledYibanVersion, "例如 5.1.8");
        final TextView textViewTv2 = tv("", 12.0f, -5036514, false);
        textViewTv2.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(textViewTv2);
        Button buttonChipBtn = chipBtn("如何获取官方 UUID");
        buttonChipBtn.setTextSize(12.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, dp(38.0f));
        layoutParams.topMargin = dp(8.0f);
        linearLayout2.addView(buttonChipBtn, layoutParams);
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m40lambda$showRealBindDialog$0$comgdufchuxiaoMainActivity(view);
            }
        });
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(8388629);
        linearLayout3.setPadding(0, dp(14.0f), 0, 0);
        Button buttonChipBtn2 = chipBtn("取消");
        buttonChipBtn2.setTextSize(14.0f);
        linearLayout3.addView(buttonChipBtn2, new LinearLayout.LayoutParams(-2, dp(44.0f)));
        buttonChipBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                dialog.dismiss();
            }
        });
        Button buttonPill = pill("确认写入", this.cPrimary, 24.0f, 14.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, dp(48.0f));
        layoutParams2.leftMargin = dp(10.0f);
        linearLayout3.addView(buttonPill, layoutParams2);
        buttonPill.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m41lambda$showRealBindDialog$2$comgdufchuxiaoMainActivity(editTextBindInput, editTextBindInput2, editTextBindInput3, editTextBindInput4, textViewTv2, dialog, view);
            }
        });
        linearLayout2.addView(linearLayout3);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout2);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        int i = (int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.92d);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setWindowAnimations(0);
            window.setLayout(i, Math.min((int) (((double) getResources().getDisplayMetrics().heightPixels) * 0.9d), dp(640.0f)));
        }
        dialog.show();
    }

    /* JADX INFO: renamed from: lambda$showRealBindDialog$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m40lambda$showRealBindDialog$0$comgdufchuxiaoMainActivity(View view) {
        showUuidHelpDialog();
    }

    /* JADX INFO: renamed from: lambda$showRealBindDialog$2$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m41lambda$showRealBindDialog$2$comgdufchuxiaoMainActivity(EditText editText, EditText editText2, EditText editText3, EditText editText4, TextView textView, Dialog dialog, View view) {
        final String strTrim = editText.getText().toString().trim();
        final String strTrim2 = editText2.getText().toString().trim();
        final String strTrim3 = editText3.getText().toString().trim();
        final String strTrim4 = editText4.getText().toString().trim();
        if (strTrim.isEmpty() || strTrim.length() > 36) {
            textView.setText("UUID 为空或超过 36 位，服务端无法写入");
            return;
        }
        if (strTrim2.isEmpty() || strTrim3.isEmpty() || strTrim4.isEmpty()) {
            textView.setText("机型、系统版本、易班版本都不能为空");
            return;
        }
        String str = "";
        if (!strTrim2.equalsIgnoreCase(YgjClient.deviceModel())) {
            str = "\n注意：机型与本机（" + YgjClient.deviceModel() + "）不一致，可能是在给另一台手机绑定。";
        }
        if (!strTrim3.equalsIgnoreCase(Build.VERSION.RELEASE)) {
            str = str + "\n注意：系统版本与本机（" + Build.VERSION.RELEASE + "）不一致。";
        }
        String strInstalledYibanVersion = installedYibanVersion();
        if (!strInstalledYibanVersion.isEmpty() && !strTrim4.equals(strInstalledYibanVersion)) {
            str = str + "\n注意：易班版本与本机（" + strInstalledYibanVersion + "）不一致。";
        }
        String str2 = "即将把以下设备写入易广金数据库：\nUUID：" + strTrim + "（" + strTrim.length() + " 位）\n机型：" + strTrim2 + "\n系统：" + strTrim3 + "\n易班版本：" + strTrim4 + "\n\n写入后官方易班应不再弹窗；静签仍使用伪绑定签到，不会重复写。" + str + "\n确认写入？";
        dialog.dismiss();
        m3Dialog("确认真实绑定", str2, "确认写入", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.22
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m42lambda$showRealBindDialog$3$comgdufchuxiaoMainActivity(strTrim, strTrim2, strTrim3, strTrim4);
            }
        }, "取消", null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX INFO: renamed from: doRealBind, reason: merged with bridge method [inline-methods] */
    public void m42lambda$showRealBindDialog$3$comgdufchuxiaoMainActivity(final String str, final String str2, final String str3, final String str4) {
        Toast.makeText(this, "正在写入真实设备…", 0).show();
        new Thread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.13
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m18lambda$doRealBind$0$comgdufchuxiaoMainActivity(str, str2, str3, str4);
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$doRealBind$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m18lambda$doRealBind$0$comgdufchuxiaoMainActivity(String str, String str2, String str3, String str4) {
        String str5 = str;
        String str6 = str2;
        String str7 = str3;
        String str8 = str4;
        YgjClient.BindResult bindResultBindReal;
        try {
            bindResultBindReal = new YgjClient().bindReal(token(), str5, str6, str7, str8);
        } catch (Throwable th) {
            YgjClient.BindResult bindResult = new YgjClient.BindResult();
            bindResult.code = -99;
            bindResult.msg = th.getMessage() == null ? th.toString() : th.getMessage();
            bindResultBindReal = bindResult;
        }
        final String str9 = str7;
        final String str10 = str6;
        final String str11 = str5;
        final YgjClient.BindResult bindResult2 = bindResultBindReal;
        runOnUiThread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.40
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m19lambda$doRealBind$1$comgdufchuxiaoMainActivity(bindResult2, str11, str10, str8, str9);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$doRealBind$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m19lambda$doRealBind$1$comgdufchuxiaoMainActivity(YgjClient.BindResult bindResult, String str, String str2, String str3, String str4) {
        String str5;
        if (bindResult.ok) {
            this.sp.edit().putString("officialUuid", str).putString("bindModel", str2).putString("officialAppVersion", str3).apply();
            m3Dialog("真实绑定成功", "记录 " + (bindResult.activeId.isEmpty() ? "?" : bindResult.activeId) + " 已 active。\nUUID：" + maskUuid(str) + "\n机型：" + str2 + "\n系统：" + str4 + "\n易班：" + str3 + "\n\n请保持易班当前版本，不要升级/清数据。", "知道了", null, null, null);
        } else {
            if (bindResult.msg == null || bindResult.msg.isEmpty()) {
                str5 = "code=" + bindResult.code + " state=" + bindResult.state;
            } else {
                str5 = bindResult.msg;
            }
            String str6 = "\n\n静签仍使用伪绑定；没有产生 pending。";
            if (bindResult.code == 2) {
                if ("2".equals(bindResult.state)) {
                    str6 = "\n\n静签仍使用伪绑定；没有产生 pending。\n有解绑申请待审批，审批前不能写入。";
                } else if ("1".equals(bindResult.state)) {
                    str6 = "\n\n静签仍使用伪绑定；没有产生 pending。\n账号已有其他 active 设备，静签不处理设备不一致。";
                }
            }
            m3Dialog("真实绑定未完成", str5 + str6, "知道了", null, null, null);
        }
        refreshDeviceStatus();
    }

    void showUuidHelpDialog() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(dp(20.0f), dp(24.0f), dp(20.0f), dp(24.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackground(bg(this.cCard, 24.0f));
        linearLayout2.setPadding(dp(22.0f), dp(20.0f), dp(22.0f), dp(16.0f));
        linearLayout2.addView(tv("如何获取官方 UUID", 19.0f, this.cInk, true));
        TextView textViewTv = tv("1. 在易班 App 里点「扫一扫」，扫描下面的二维码。\n2. 页面会显示 UUID、deviceModel、systemVersion、appVersion。\n3. 真实绑定填四个值；0 active 的临时校验只填 UUID（必须 >36 位）。\n\n页面只读，不会调用易广金绑定接口。", 13.0f, this.cSub, false);
        textViewTv.setLineSpacing(dp(5.0f), 1.0f);
        textViewTv.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(textViewTv);
        ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try {
            imageView.setImageBitmap(makeQR("https://aka.doubaocdn.com/s/H3EonRL8Vo", dp(200.0f)));
        } catch (Exception e) {
            Logx.e("ui", "生成只读页二维码失败", e);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(200.0f), dp(200.0f));
        layoutParams.gravity = 1;
        layoutParams.topMargin = dp(10.0f);
        linearLayout2.addView(imageView, layoutParams);
        TextView textViewTv2 = tv("页面：https://aka.doubaocdn.com/s/H3EonRL8Vo", 11.0f, this.cSub, false);
        textViewTv2.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(textViewTv2);
        Button buttonChipBtn = chipBtn("关闭");
        buttonChipBtn.setTextSize(14.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, dp(44.0f));
        layoutParams2.gravity = 8388613;
        layoutParams2.topMargin = dp(12.0f);
        linearLayout2.addView(buttonChipBtn, layoutParams2);
        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.gduf.chuxiao.MainActivity.47
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        dialog.setContentView(linearLayout);
        int i = (int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.9d);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setWindowAnimations(0);
            window.setLayout(i, -2);
        }
        dialog.show();
    }

    String installedYibanVersion() {
        try {
            return getPackageManager().getPackageInfo("com.yiban.app", 0).versionName;
        } catch (Throwable th) {
            return "";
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

    static String param(String str, String str2) {
        try {
            int iIndexOf = str.indexOf(63);
            if (iIndexOf < 0) {
                return null;
            }
            for (String str3 : str.substring(iIndexOf + 1).split("&")) {
                int iIndexOf2 = str3.indexOf(61);
                if (iIndexOf2 > 0 && URLEncoder.encode(str2, "UTF-8").equals(str3.substring(0, iIndexOf2))) {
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

    static String multipartLogin(String str) {
        String str2 = "----GDUFBoundary" + System.currentTimeMillis();
        StringBuilder sb = new StringBuilder();
        sb.append("--").append(str2).append("\r\nContent-Disposition: form-data; name=\"loginToken\"\r\n\r\n\r\n");
        sb.append("--").append(str2).append("\r\nContent-Disposition: form-data; name=\"verify_request\"\r\n\r\n").append(str).append("\r\n");
        sb.append("--").append(str2).append("--\r\n");
        return sb.toString();
    }

    static class QRResult {
        String qr = "";
        String name = "";
        String start = "";
        String end = "";
        String type = "出";
        String oid = "";

        QRResult() {
        }
    }

    static class ReturnState {
        final String code;
        final String message;

        ReturnState(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    String prepareSession() throws Exception {
        this.cookies.clear();
        String str = token();
        if (str.isEmpty()) {
            throw new Exception("TOKEN_EMPTY");
        }
        String strFetchVerify = fetchVerify(str);
        if (strFetchVerify == null || strFetchVerify.isEmpty()) {
            throw new Exception("TOKEN_EXPIRED");
        }
        String str2 = "----GDUFBoundary" + System.currentTimeMillis();
        HashMap map = new HashMap();
        map.put("Content-Type", "multipart/form-data; boundary=" + str2);
        map.put("X-Requested-With", "XMLHttpRequest");
        map.put("Cookie", "client=iOS");
        JSONObject jSONObject = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/login.ashx?flag=login", "--" + str2 + "\r\nContent-Disposition: form-data; name=\"loginToken\"\r\n\r\n\r\n--" + str2 + "\r\nContent-Disposition: form-data; name=\"verify_request\"\r\n\r\n" + strFetchVerify + "\r\n--" + str2 + "--\r\n", map).body);
        if (jSONObject.optInt("code") != 0) {
            String strOptString = jSONObject.optString("yibanUrl", "");
            if (jSONObject.optInt("code") == 3 && !strOptString.isEmpty()) {
                throw new Exception("NEED_YIBAN_AUTH|" + strOptString);
            }
            throw new Exception("ygj 登录失败：" + clean(jSONObject.optString("msg")));
        }
        String strOptString2 = jSONObject.optString("goToUrl", "");
        int iIndexOf = strOptString2.indexOf("studentID=");
        String str3 = iIndexOf >= 0 ? strOptString2.substring(iIndexOf + 10).split("[^0-9]")[0] : "";
        this.studentID = str3;
        this.cookies.put("client", "iOS");
        if (!str3.isEmpty()) {
            this.cookies.put("studentID", str3);
        }
        this.gh = new HashMap();
        this.gh.put("X-Requested-With", "XMLHttpRequest");
        this.gh.put("Referer", "https://ygj.gduf.edu.cn/ygj2024/student-default.aspx?studentID=" + str3);
        req("GET", BASE + strOptString2, null, this.gh);
        req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=getNotice", form(mapOf("studentID", str3)), this.gh);
        return str3;
    }

    void attestForQr(String str) throws Exception {
        JSONObject jSONObject;
        JSONArray jSONArrayOptJSONArray = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=getStudentDevice", form(mapOf("studentID", str)), this.gh).body).optJSONArray("data");
        if (jSONArrayOptJSONArray == null) {
            throw new Exception("设备状态读取失败，无法校验出校码设备");
        }
        int i = 0;
        boolean z = false;
        while (true) {
            if (i >= jSONArrayOptJSONArray.length()) {
                jSONObject = null;
                break;
            }
            jSONObject = jSONArrayOptJSONArray.getJSONObject(i);
            if ("1".equals(jSONObject.optString("state"))) {
                break;
            }
            String strOptString = jSONObject.optString("askDelBindDate", "");
            String strOptString2 = jSONObject.optString("delBindDate", "");
            if ("2".equals(jSONObject.optString("state")) || (!strOptString.isEmpty() && strOptString2.isEmpty())) {
                z = true;
            }
            i++;
        }
        boolean z2 = z;
        String str2 = "1";
        if (jSONObject != null) {
            String strOptString3 = jSONObject.optString("uuid", "");
            if (strOptString3.isEmpty()) {
                Logx.w("dev", "出校码设备会话：active 记录 UUID 为空，跳过校验");
                return;
            }
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("uuid", strOptString3);
            jSONObject2.put("deviceModel", jSONObject.optString("deviceModel", ""));
            jSONObject2.put("systemVersion", jSONObject.optString("systemVersion", ""));
            jSONObject2.put("appVersion", jSONObject.optString("appVersion", ""));
            JSONObject jSONObject3 = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=checkBindDevice", form(mapOf("deviceData", jSONObject2.toString(), "autoBind", "false")), this.gh).body);
            Logx.i("dev", "出校码设备会话校验 code=" + jSONObject3.optInt("code") + " state=" + jSONObject3.optString("state") + " msg=" + clean(jSONObject3.optString("msg")));
            if (jSONObject3.optInt("code") != 0) {
                Logx.w("dev", "出校码设备会话校验未通过，二维码可能失败：" + clean(jSONObject3.optString("msg")));
                return;
            }
            return;
        }
        if (!z2) {
            String string = this.sp.getString("officialUuid", "");
            if (string.isEmpty()) {
                throw new Exception("NEED_TEMP_UUID");
            }
            if (string.length() <= 36) {
                throw new Exception("TEMP_NOT_APPLICABLE");
            }
            String string2 = this.sp.getString("officialModel", YgjClient.deviceModel());
            String string3 = this.sp.getString("officialSys", Build.VERSION.RELEASE);
            String string4 = this.sp.getString("officialApp", installedYibanVersion());
            JSONObject jSONObject4 = new JSONObject();
            jSONObject4.put("uuid", string);
            jSONObject4.put("deviceModel", string2);
            jSONObject4.put("systemVersion", string3);
            jSONObject4.put("appVersion", string4);
            Logx.i("dev", "出校码临时校验：uuidLen=" + string.length() + " model=" + string2 + " app=" + string4);
            JSONObject jSONObject5 = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=checkBindDevice", form(mapOf("deviceData", jSONObject4.toString(), "autoBind", "true")), this.gh).body);
            int iOptInt = jSONObject5.optInt("code");
            String strOptString4 = jSONObject5.optString("state");
            String strClean = clean(jSONObject5.optString("msg"));
            Logx.i("dev", "出校码临时校验响应 code=" + iOptInt + " state=" + strOptString4 + " msg=" + strClean);
            JSONArray jSONArrayOptJSONArray2 = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/device.ashx?flag=getStudentDevice", form(mapOf("studentID", str)), this.gh).body).optJSONArray("data");
            int length = jSONArrayOptJSONArray2 == null ? 0 : jSONArrayOptJSONArray2.length();
            int i2 = 0;
            if (jSONArrayOptJSONArray2 != null) {
                int i3 = 0;
                while (i2 < jSONArrayOptJSONArray2.length()) {
                    String str3 = str2;
                    if (str3.equals(jSONArrayOptJSONArray2.getJSONObject(i2).optString("state"))) {
                        i3++;
                    }
                    i2++;
                    str2 = str3;
                }
                i2 = i3;
            }
            Logx.i("dev", "出校码临时校验复查 rows=" + jSONArrayOptJSONArray.length() + "→" + length + " active=" + i2);
            if (length > jSONArrayOptJSONArray.length() || i2 > 0) {
                Logx.e("dev", "出校码临时校验意外落库，停止；rowsBefore=" + jSONArrayOptJSONArray.length() + " rowsAfter=" + length + " activeAfter=" + i2, null);
                throw new Exception("TEMP_LANDED");
            }
            if (iOptInt != 0) {
                throw new Exception("临时设备校验失败：" + strClean);
            }
            return;
        }
        throw new Exception("TEMP_PENDING");
    }

    String findLatestRecord(String str, String str2) {
        try {
            JSONArray jSONArrayOptJSONArray = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/outschool.ashx?flag=getMyOutSchool", form(mapOf("studentID", str)), this.gh).body).optJSONArray("data");
            if (jSONArrayOptJSONArray != null) {
                for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                    JSONObject jSONObject = jSONArrayOptJSONArray.getJSONObject(i);
                    if (str2.equals(jSONObject.optString("type", ""))) {
                        return jSONObject.optString("outSchoolID", "");
                    }
                }
            }
        } catch (Exception e) {
        }
        return "";
    }

    QRResult loadQRForRecord(String str, String str2, String str3) throws Exception {
        QRResult qRResult = new QRResult();
        qRResult.oid = str2;
        qRResult.type = str3;
        String str4 = "https://ygj.gduf.edu.cn/ygj2024/outschool/student-outschool.aspx?type=" + URLEncoder.encode(str3, "UTF-8") + "&outSchoolID=" + str2;
        HashMap map = new HashMap(this.gh);
        map.put("Referer", str4);
        req("GET", str4, null, map);
        JSONObject jSONObject = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/outschool.ashx?flag=getPassRecord", form(mapOf("studentID", str, "outSchoolID", str2, "type", str3)), map).body);
        if (jSONObject.optInt("code") != 0) {
            throw new Exception("读取凭证失败：" + clean(jSONObject.optString("msg")));
        }
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("data");
        if (jSONArrayOptJSONArray == null || jSONArrayOptJSONArray.length() == 0) {
            throw new Exception("凭证不存在或已过期");
        }
        JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(0);
        qRResult.name = jSONObject2.optString("studentName", jSONObject2.optString("name", ""));
        qRResult.start = jSONObject2.optString("startTime", jSONObject2.optString("startDate", ""));
        qRResult.end = jSONObject2.optString("endTime", jSONObject2.optString("endDate", ""));
        JSONObject jSONObject3 = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/outschool.ashx?flag=getQrcode", form(mapOf("outSchoolID", str2)), map).body);
        if (jSONObject3.optInt("code") != 0) {
            throw new Exception("取二维码失败：" + clean(jSONObject3.optString("msg")));
        }
        qRResult.qr = jSONObject3.optString("qrcode", "");
        if (qRResult.qr.isEmpty()) {
            throw new Exception("二维码为空");
        }
        return qRResult;
    }

    void finishQR(QRResult qRResult, final int i) throws Exception {
        final Bitmap bitmapMakeQR = makeQR(qRResult.qr + (System.currentTimeMillis() / 1000), 720);
        if (!qRResult.name.isEmpty()) {
            this.lastName = qRResult.name;
        }
        if (!qRResult.start.isEmpty()) {
            this.lastStart = qRResult.start;
        }
        if (!qRResult.end.isEmpty()) {
            this.lastEnd = qRResult.end;
        }
        final boolean zEquals = "入".equals(qRResult.type);
        final String str = this.lastName;
        final String str2 = this.lastStart;
        final String strTimeNow = timeNow();
        final long time = parseTime(this.lastEnd);
        this.ui.post(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.32
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m22lambda$finishQR$0$comgdufchuxiaoMainActivity(i, zEquals, str, str2, bitmapMakeQR, time, strTimeNow);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$finishQR$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m22lambda$finishQR$0$comgdufchuxiaoMainActivity(int i, boolean z, String str, String str2, Bitmap bitmap, long j, String str3) {
        String str4;
        String str5;
        if (i != this.gen || this.qrView == null) {
            return;
        }
        this.titleView.setText(z ? "入校凭证" : "出校凭证");
        String str6 = "";
        if (str.isEmpty()) {
            str5 = "";
        } else {
            if (this.studentID.isEmpty()) {
                str4 = "";
            } else {
                str4 = "（" + this.studentID + "）";
            }
            str5 = str + str4;
        }
        TextView textView = this.nameView;
        if (!str5.isEmpty()) {
            str6 = str5 + " · " + dayOf(str2) + (z ? " 入校" : " 出校");
        }
        textView.setText(str6);
        this.qrView.setVisibility(0);
        if (this.placeholder != null) {
            this.placeholder.setVisibility(8);
        }
        if (this.refreshBtn != null) {
            this.refreshBtn.setText("刷新凭证");
        }
        if (this.stateChip != null) {
            this.stateChip.setText("有效中");
        }
        if (this.progBar != null) {
            this.progBar.setProgress(1000);
        }
        this.qrView.setImageBitmap(bitmap);
        this.endAt = j;
        this.lastInbound = z;
        this.statusView.setText("凭证 " + str3 + " 生成，每 60 秒自动刷新");
        this.nextRefreshAt = System.currentTimeMillis() + 60000;
        scheduleTick(i);
    }

    void doRefresh(int i) throws Exception {
        String strPrepareSession = prepareSession();
        attestForQr(strPrepareSession);
        JSONObject jSONObject = new JSONObject(req("POST", "https://ygj.gduf.edu.cn/Handler/outschool.ashx?flag=autoCreateOutSchoolRecord", form(mapOf("studentID", strPrepareSession)), this.gh).body);
        if (jSONObject.optInt("code") != 0) {
            throw new Exception("生成凭证失败：" + clean(jSONObject.optString("msg")));
        }
        String strOptString = jSONObject.optString("outSchoolID", "");
        String strOptString2 = jSONObject.optString("type", "出");
        String str = strOptString2.isEmpty() ? "出" : strOptString2;
        if (strOptString.isEmpty()) {
            strOptString = findLatestRecord(strPrepareSession, str);
        }
        if (strOptString.isEmpty()) {
            throw new Exception("没有拿到凭证号，请稍后重试");
        }
        this.outSchoolID = strOptString;
        this.recType = str;
        finishQR(loadQRForRecord(strPrepareSession, strOptString, str), i);
    }

    void doOverdue() {
        if (busy) return;
        busy = true;
        if (statusView != null) statusView.setText("正在检查当前出入校状态…");
        new Thread(() -> {
            String sid = null;
            String error = null;
            ReturnState state = null;
            try {
                sid = prepareSession();
                state = checkReturnState(sid);
            } catch (Exception e) {
                error = e.getMessage() == null ? e.toString() : e.getMessage();
            }
            final String fsid = sid;
            final String ferror = error;
            final ReturnState fstate = state;
            ui.post(() -> {
                busy = false;
                if (ferror != null) {
                    handleOverdueError(ferror);
                    return;
                }
                if (fstate == null) {
                    if (statusView != null) statusView.setText("出错：没有拿到出入校状态");
                    return;
                }
                if ("ON_CAMPUS".equals(fstate.code)) {
                    if (statusView != null) statusView.setText("当前记录显示已在校，跨天返校已禁用");
                    m3Dialog("当前记录显示已在校",
                            fstate.message + "\n\n跨天返校只用于「已出校且已超时/跨天」的情况，当前不会提交任何申请。",
                            "知道了", null, null, null);
                    return;
                }
                if ("OUT_NORMAL".equals(fstate.code)) {
                    if (statusView != null) statusView.setText("当前出校尚未超时，跨天返校已禁用");
                    m3Dialog("还没有到跨天返校时间",
                            fstate.message + "\n\n请等本次出校凭证过期，或日期跨天后再试。",
                            "知道了", null, null, null);
                    return;
                }
                final String sidFinal = fsid;
                if ("OUT_OVERDUE".equals(fstate.code)) {
                    if (statusView != null) statusView.setText("已确认出校超时，等待提交…");
                    m3Dialog("跨天返校",
                            fstate.message + "\n\n将向学校提交一条「出校超时（申请进校）」：\n去向：广东省广州市天河区\n日期：今天\n次数：共一次出入\n\n提交后会生成入校凭证。",
                            "提交并生成入校码", () -> runOverdue(sidFinal), "取消", null);
                } else {
                    if (statusView != null) statusView.setText("出入校状态不确定，等待确认…");
                    m3Dialog("出入校状态不确定",
                            fstate.message + "\n\n无法确认你是「在校」还是「已出校超时」。仍要提交吗？提交可能多产生一条「出校超时（申请进校）」记录。",
                            "仍要提交", () -> runOverdue(sidFinal), "取消", null);
                }
            });
        }).start();
    }

    void handleOverdueError(String msg) {
        if ("TOKEN_EMPTY".equals(msg)) { showSetup(false); return; }
        if ("TOKEN_EXPIRED".equals(msg)) { showSetup(true); return; }
        if (msg != null && msg.startsWith("NEED_YIBAN_AUTH|")) {
            final String url = msg.substring("NEED_YIBAN_AUTH|".length());
            if (statusView != null) statusView.setText("你的易班账号还没有授权「易广金」");
            m3Dialog("需要先在易班授权一次",
                    "这个易班账号还没有授权过「易广金」。\n\n点「去授权」会用浏览器打开易班授权页，登录易班账号后点「同意授权」，完成后回到静签再试。",
                    "去授权", () -> {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                        } catch (Exception ex) {
                            Toast.makeText(MainActivity.this, "没有可用的浏览器，请手动打开授权页", Toast.LENGTH_LONG).show();
                        }
                    },
                    "取消", null);
            return;
        }
        if (statusView != null) statusView.setText("出错：" + msg);
        m3Dialog("跨天返校检查失败", msg == null ? "未知错误" : msg, "知道了", null, null, null);
    }

    // getMyOutSchool 只返回“出入校申报”列表，真正的 useTime 在 getPassRecord 里。
    // 旧逻辑直接在申报行上读 useTime，导致永远读不到已使用记录，所有状态都落到 UNKNOWN。
    JSONObject passRecordForState(String sid, String oid, String type) {
        try {
            Map<String, String> h = new HashMap<>(gh);
            h.put("Referer", BASE + "/ygj2024/outschool/student-index.aspx");
            Resp pr = req("POST", BASE + "/Handler/outschool.ashx?flag=getPassRecord",
                    form(mapOf("studentID", sid, "outSchoolID", oid, "type", type)), h);
            JSONObject pj = new JSONObject(pr.body);
            if (pj.optInt("code") != 0) return null;
            JSONArray arr = pj.optJSONArray("data");
            if (arr == null || arr.length() == 0) return null;
            JSONObject o = arr.getJSONObject(0);
            if (o.optString("type", "").trim().isEmpty()) o.put("type", type);
            return o;
        } catch (Exception e) {
            return null;
        }
    }

    ReturnState checkReturnState(String sid) {
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new java.util.Date());
        try {
            Resp mr = req("POST", BASE + "/Handler/outschool.ashx?flag=getMyOutSchool",
                    form(mapOf("studentID", sid)), gh);
            JSONObject mj = new JSONObject(mr.body);
            if (mj.optInt("code") != 0) {
                return new ReturnState("UNKNOWN", "读取记录失败：" + clean(mj.optString("msg")));
            }
            JSONArray arr = mj.optJSONArray("data");
            if (arr == null || arr.length() == 0) {
                return new ReturnState("UNKNOWN", "没有查到出入校申报记录。");
            }

            java.util.ArrayList<JSONObject> rows = new java.util.ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) rows.add(o);
            }
            java.util.Collections.sort(rows, new java.util.Comparator<JSONObject>() {
                @Override
                public int compare(JSONObject a, JSONObject b) {
                    long ta = parseTime(a.optString("submitDate",
                            a.optString("startDate", a.optString("startTime", ""))));
                    long tb = parseTime(b.optString("submitDate",
                            b.optString("startDate", b.optString("startTime", ""))));
                    return Long.compare(tb, ta);
                }
            });

            // 最近申报最多查 6 条，每条查「出」「入」两个方向的凭证记录；找到已使用记录就停。
            int limit = Math.min(rows.size(), 6);
            for (int ri = 0; ri < limit; ri++) {
                JSONObject x = rows.get(ri);
                String oid = x.optString("outSchoolID", "").trim();
                if (oid.isEmpty()) continue;
                JSONObject outRec = passRecordForState(sid, oid, "出");
                JSONObject inRec = passRecordForState(sid, oid, "入");

                JSONObject cand = null;
                long candMs = -1;
                for (int k = 0; k < 2; k++) {
                    JSONObject r = (k == 0 ? outRec : inRec);
                    if (r == null) continue;
                    long t = parseTime(r.optString("useTime", "").trim());
                    if (t <= 0) continue;
                    if (t >= candMs) {
                        candMs = t;
                        cand = r;
                    }
                }
                if (cand == null) continue;

                String type = cand.optString("type", "").trim();
                String use = cand.optString("useTime", "");
                if ("入".equals(type) || "入校".equals(type)) {
                    return new ReturnState("ON_CAMPUS", "最近一条有效记录是入校（" + use + "）。");
                }
                if ("出".equals(type) || "出校".equals(type)) {
                    String startText = cand.optString("startTime", "").trim();
                    if (startText.isEmpty()) startText = cand.optString("startDate", "").trim();
                    if (startText.isEmpty()) startText = use;
                    String endText = cand.optString("endTime", "").trim();
                    if (endText.isEmpty()) endText = cand.optString("endDate", "").trim();
                    long end = parseTime(endText);
                    String startDay = dayOf(startText);
                    boolean crossDay = !startDay.isEmpty() && !today.equals(startDay);
                    boolean expired = end > 0 && System.currentTimeMillis() > end;
                    if (expired || crossDay) {
                        return new ReturnState("OUT_OVERDUE",
                                "最近一次出校已超时" + (crossDay ? "，且日期已跨天" : "（凭证有效期已过）") + "。");
                    }
                    return new ReturnState("OUT_NORMAL",
                            "最近一次出校尚未超时" + (endText.isEmpty() ? "，也还没有跨天。" : "，凭证有效期至 " + endText + "。"));
                }
                return new ReturnState("UNKNOWN", "最近一条有效记录的出入校方向无法识别（type=" + type + "）。");
            }
            return new ReturnState("UNKNOWN", "最近 " + limit + " 条申报里没有查到已使用的出入校凭证记录。");
        } catch (Exception e) {
            return new ReturnState("UNKNOWN", "读取记录失败：" + (e.getMessage() == null ? e.toString() : e.getMessage()));
        }
    }

    void runOverdue(String sid) {
        if (busy) return;
        if (sid == null || sid.isEmpty()) {
            if (statusView != null) statusView.setText("出错：没有拿到学号，请重新登录");
            return;
        }
        busy = true;
        final int my = ++gen;
        if (statusView != null) statusView.setText("正在提交出校超时（申请进校）…");
        new Thread(() -> {
            try {
                finishQR(applyOverdueReturn(sid), my);
            } catch (final Exception e) {
                ui.post(() -> {
                    if (statusView != null && my == gen) {
                        String m = e.getMessage() == null ? "" : e.getMessage();
                        statusView.setText(m.startsWith("提交成功") ? m : "出错：" + m);
                    }
                });
            } finally {
                busy = false;
            }
        }).start();
    }

    QRResult applyOverdueReturn(String sid) throws Exception {
        attestForQr(sid);
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new java.util.Date());
        String addPage = BASE + "/ygj2024/outschool/student-add.aspx";
        Map<String, String> h = new HashMap<>(gh);
        h.put("Referer", addPage);
        req("GET", addPage, null, h);
        Map<String, String> f = mapOf(
                "outSchoolID", "0", "studentID", sid, "days", "1", "passNum", "共一次出入",
                "outType", "CXCS", "outTypeName", "出校超时（申请进校）",
                "outAddress", "广东省广州市天河区", "startDate", today, "endDate", today,
                "linkName", "", "linkPhone", "", "phone", "", "images", "", "picture1", "", "picture2", "");
        Resp sr = req("POST", BASE + "/Handler/outschool.ashx?flag=save", form(f), h);
        JSONObject sj = new JSONObject(sr.body);
        if (sj.optInt("code") != 0) throw new Exception("提交失败：" + clean(sj.optString("msg")));
        String preferred = sj.optString("outSchoolID", "");
        if ("0".equals(preferred)) preferred = "";
        JSONArray arr = null;
        try {
            Resp mr = req("POST", BASE + "/Handler/outschool.ashx?flag=getMyOutSchool",
                    form(mapOf("studentID", sid)), h);
            arr = new JSONObject(mr.body).optJSONArray("data");
        } catch (Exception e) {
            Logx.w("overdue", "提交后读取记录失败，先用 save 返回的 ID：" + e.getMessage());
        }
        String oid = selectOverdueRecord(arr, preferred, today);
        if (oid.isEmpty()) {
            throw new Exception("提交成功，但学校端还没有生成入校凭证记录，请稍后刷新重试");
        }
        outSchoolID = oid;
        recType = "入";
        Logx.i("overdue", "提交成功，使用凭证 " + oid + "（只查入校 type，不做出校/入校双查）");
        return loadQRForRecordWithRetry(sid, oid);
    }

    String selectOverdueRecord(JSONArray arr, String preferred, String today) throws Exception {
        if (arr == null) return preferred == null ? "" : preferred;
        JSONObject preferredRow = null;
        JSONObject todayRow = null;
        long todayMs = -1;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            String id = o.optString("outSchoolID", "");
            if (!preferred.isEmpty() && preferred.equals(id)) preferredRow = o;
            String name = o.optString("outTypeName", "");
            String type = o.optString("outType", "");
            String start = o.optString("startTime", o.optString("startDate", ""));
            String day = dayOf(start);
            boolean cross = name.contains("超时") || "CXCS".equals(type);
            if (cross && today.equals(day)) {
                long t = parseTime(start);
                if (t >= todayMs) {
                    todayMs = t;
                    todayRow = o;
                }
            }
        }
        if (todayRow != null) return todayRow.optString("outSchoolID", "");
        if (preferredRow != null) return preferred;
        return "";
    }

    QRResult loadQRForRecordWithRetry(String sid, String oid) throws Exception {
        Exception last = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                return loadQRForRecord(sid, oid, "入");
            } catch (Exception e) {
                last = e;
                if (attempt == 0) {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        throw new Exception("提交成功，但入校凭证还没生成（可能仍在审批/生成中），请稍后刷新重试", last);
    }

    static long parseTime(String str) {
        if (str == null) {
            return 0L;
        }
        String s = str.trim().replace('/', '-').replace('T', ' ');
        if (s.length() >= 19) {
            s = s.substring(0, 19);
        }
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(pattern, Locale.US);
                f.setLenient(false);
                return f.parse(s).getTime();
            } catch (Exception ignored) {
            }
        }
        return 0L;
    }

    static String dayOf(String str) {
        if (str == null) {
            return "";
        }
        String strReplace = str.trim().replace('/', '-');
        return strReplace.length() >= 10 ? strReplace.substring(0, 10) : strReplace;
    }

    static String timeNow() {
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
    }

    void scheduleTick(final int i) {
        this.ui.postDelayed(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.1
            final /* synthetic */ MainActivity this$0 = MainActivity.this;

            @Override // java.lang.Runnable
            public void run() {
                if (this.this$0.countdownView == null || i != this.this$0.gen) {
                    return;
                }
                long jCurrentTimeMillis = System.currentTimeMillis();
                long j = this.this$0.nextRefreshAt;
                MainActivity mainActivity = this.this$0;
                if (jCurrentTimeMillis >= j) {
                    mainActivity.refresh();
                    return;
                }
                if (mainActivity.endAt > 0) {
                    long j2 = (this.this$0.endAt - jCurrentTimeMillis) / 1000;
                    MainActivity mainActivity2 = this.this$0;
                    if (j2 <= 0) {
                        mainActivity2.countdownView.setText("该凭证已失效，正在重新生成…");
                        this.this$0.refresh();
                        return;
                    }
                    mainActivity2.countdownView.setText(String.format(Locale.US, "该凭证 %02d:%02d 后将失效，请尽快%s校", Long.valueOf(j2 / 60), Long.valueOf(j2 % 60), this.this$0.lastInbound ? "入" : "出"));
                }
                this.this$0.ui.postDelayed(this, 1000L);
            }
        }, 1000L);
    }

    void refresh() {
        if (this.busy) {
            return;
        }
        this.busy = true;
        final int i = this.gen + 1;
        this.gen = i;
        if (this.statusView != null) {
            this.statusView.setText("正在生成…");
        }
        new Thread(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.9
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m26lambda$refresh$0$comgdufchuxiaoMainActivity(i);
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$refresh$0$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m26lambda$refresh$0$comgdufchuxiaoMainActivity(final int i) {
        try {
            try {
                doRefresh(i);
            } catch (Exception e) {
                final String message = e.getMessage() == null ? "" : e.getMessage();
                this.ui.post(new Runnable() { // from class: com.gduf.chuxiao.MainActivity.14
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.m27lambda$refresh$1$comgdufchuxiaoMainActivity(i, message);
                    }
                });
            }
        } finally {
            this.busy = false;
        }
    }

    /* JADX INFO: renamed from: lambda$refresh$1$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m27lambda$refresh$1$comgdufchuxiaoMainActivity(int i, String str) {
        if (i != this.gen) {
            return;
        }
        if ("TOKEN_EMPTY".equals(str)) {
            showSetup(false);
            return;
        }
        if ("TOKEN_EXPIRED".equals(str)) {
            showSetup(true);
            return;
        }
        if ("NEED_TEMP_UUID".equals(str)) {
            if (this.statusView != null) {
                this.statusView.setText("本机未落库，出校码需要一次临时校验");
            }
            showTempQrDialog();
            return;
        }
        if ("TEMP_NOT_APPLICABLE".equals(str)) {
            if (this.statusView != null) {
                this.statusView.setText("本机 UUID≤36，临时校验不适用");
            }
            m3Dialog("本机不能走临时校验", "本机官方 UUID ≤36 位。临时校验只接受 >36 位，否则会真实落库。\n\n请使用「尝试真实绑定」，或在官方易班完成绑定后再生成出校码。", "知道了", null, null, null);
            return;
        }
        if ("TEMP_PENDING".equals(str)) {
            if (this.statusView != null) {
                this.statusView.setText("有解绑申请待审批，暂不能临时校验");
            }
        } else if ("TEMP_LANDED".equals(str)) {
            if (this.statusView != null) {
                this.statusView.setText("临时校验意外落库，已停止");
            }
            m3Dialog("临时校验已停止", "这次临时校验意外新增了设备记录。请不要再继续点生成凭证，并把运行日志里带 dev 的行发给我。", "知道了", null, null, null);
        } else {
            if (str.startsWith("NEED_YIBAN_AUTH|")) {
                final String strSubstring = str.substring("NEED_YIBAN_AUTH|".length());
                if (this.statusView != null) {
                    this.statusView.setText("你的易班账号还没有授权「易广金」");
                }
                m3Dialog("需要先在易班授权一次", "这个易班账号还没有授权过「易广金」。\n\n点「去授权」会用浏览器打开易班授权页，登录易班账号后点「同意授权」，完成后回到静签再点生成凭证即可。", "去授权", new Runnable() { // from class: com.gduf.chuxiao.MainActivity.41
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.m28lambda$refresh$2$comgdufchuxiaoMainActivity(strSubstring);
                    }
                }, "取消", null);
                return;
            }
            if (this.statusView != null) {
                this.statusView.setText("出错：" + str);
            }
        }
    }

    /* JADX INFO: renamed from: lambda$refresh$2$com-gduf-chuxiao-MainActivity, reason: not valid java name */
    /* synthetic */ void m28lambda$refresh$2$comgdufchuxiaoMainActivity(String str) {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
        } catch (Exception e) {
            Toast.makeText(this, "没有可用的浏览器，请手动打开授权页", 1).show();
        }
    }

    static Map<String, String> mapOf(String... strArr) {
        HashMap map = new HashMap();
        int i = 0;
        while (true) {
            int i2 = i + 1;
            if (i2 >= strArr.length) {
                return map;
            }
            map.put(strArr[i], strArr[i2]);
            i += 2;
        }
    }

    Bitmap makeQR(String str, int i) throws Exception {
        HashMap map = new HashMap();
        map.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        map.put(EncodeHintType.MARGIN, 1);
        BitMatrix bitMatrixEncode = new QRCodeWriter().encode(str, BarcodeFormat.QR_CODE, i, i, map);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        for (int i2 = 0; i2 < i; i2++) {
            for (int i3 = 0; i3 < i; i3++) {
                bitmapCreateBitmap.setPixel(i3, i2, bitMatrixEncode.get(i3, i2) ? -16777216 : -1);
            }
        }
        return bitmapCreateBitmap;
    }
}
