package com.mrcode.myapplication;

import android.accessibilityservice.AccessibilityService;
import android.app.Service;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.IBinder;
import android.provider.Browser;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.webkit.WebBackForwardList;
import android.webkit.WebHistoryItem;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import static com.mrcode.myapplication.MainActivity.webView;

public class LogUrlService  extends AccessibilityService {
    private HashMap<String, Long> previousUrlDetections = new HashMap<>();
    public String browserApp="";
    public String browserUrl="";
    //DB
    private static DBmain dBmain;
    private static SQLiteDatabase sqLiteDatabase;
    public static String []urlSite;
    int []id;
    public static PrefConfig prefConfig;

    public static String siteTitle="";
    private static boolean checkurl;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        dBmain = new DBmain(getApplicationContext());
        sqLiteDatabase = dBmain.getReadableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from sitelist",null);

        final int eventType = event.getEventType();
        switch(eventType) {

            case AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED:

            case AccessibilityEvent.TYPE_WINDOWS_CHANGED:
            case AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED: {
                AccessibilityNodeInfo parentNodeInfo = event.getSource();
                if (parentNodeInfo == null) {
                    return;
                }

                String packageName = event.getPackageName().toString();
                SupportedBrowserConfig browserConfig = null;
                for (SupportedBrowserConfig supportedConfig: getSupportedBrowsers()) {
                    if (supportedConfig.packageName.equals(packageName)) {
                        browserConfig = supportedConfig;
                    }
                }
                //this is not supported browser, so exit
                if (browserConfig == null) {
                    return;
                }

                String capturedUrl = captureUrl(parentNodeInfo, browserConfig);
                parentNodeInfo.recycle();

                if (capturedUrl == null) {
                    return;
                }

                long eventTime = event.getEventTime();

                String detectionId = packageName + ", and url " + capturedUrl;
                //noinspection ConstantConditions
                long lastRecordedTime = previousUrlDetections.containsKey(detectionId) ? previousUrlDetections.get(detectionId) : 0;
                //some kind of redirect throttling
                String redirectUrl = "https://www.google.com";
                if (eventTime - lastRecordedTime > 2000) {
                    if (cursor.getCount()>0) {
                        urlSite = new String[cursor.getCount()];
                        int i = 0;
                        while (cursor.moveToNext()) {
                            if (capturedUrl.contains(urlSite[i] = cursor.getString(1))) {
                                checkurl = true;
                                //intialize PrefConfig
                                prefConfig = new PrefConfig(getApplicationContext());
                                performRedirect(redirectUrl, browserConfig.packageName.toString());
                                //MainActivity.sendSms(capturedUrl,prefConfig.reedPhone());
                                //Send SMS Message
                                SendSms sendSms = new SendSms(capturedUrl,prefConfig.reedPhone());
                                sendSms.exsendSms();
                            }
                            i++;
                        }
                    }

                    previousUrlDetections.put(detectionId, eventTime);
                    //analyzeCapturedUrl(capturedUrl, browserConfig.packageName);

                    if (!packageName.equals(browserApp)) {
                        if (android.util.Patterns.WEB_URL.matcher(capturedUrl).matches()) {

                            Log.d("Browser", browserApp + "  :  " + capturedUrl);
                            //BlockUrlFragment.onBrowserRecv(packageName , capturedUrl);
                            onBrowserRecv(packageName , capturedUrl);
                            browserApp = packageName;
                            browserUrl = capturedUrl;
                        }
                    } else {
                        if (!capturedUrl.equals(browserUrl)) {
                            if (android.util.Patterns.WEB_URL.matcher(capturedUrl).matches()) {
                                browserUrl = capturedUrl;
                                Log.d("Browser", packageName + "   " + capturedUrl);
                                //BlockUrlFragment.onBrowserRecv(packageName , capturedUrl);
                                onBrowserRecv(packageName , capturedUrl);
                            }
                        }
                    }

                    /*for (BlackList blockurl: getBlackList()) {
                        if (capturedUrl.contains(blockurl.url)) {
                            performRedirect(redirectUrl, browserConfig.packageName);

                        }
                    }*/
                }
            }
            break;
        }
    }

    private static class SupportedBrowserConfig {
        public String packageName, addressBarId;
        public SupportedBrowserConfig(String packageName, String addressBarId) {
            this.packageName = packageName;
            this.addressBarId = addressBarId;
        }
    }


    /** @return a list of supported browser configs
     * This list could be instead obtained from remote server to support future browser updates without updating an app */
    @NonNull
    private static List<SupportedBrowserConfig> getSupportedBrowsers() {
        List<SupportedBrowserConfig> browsers = new ArrayList<>();
        browsers.add( new SupportedBrowserConfig("com.android.chrome", "com.android.chrome:id/url_bar"));
        browsers.add( new SupportedBrowserConfig("org.mozilla.firefox", "org.mozilla.firefox:id/mozac_browser_toolbar_url_view"));
        browsers.add( new SupportedBrowserConfig("com.opera.browser", "com.opera.browser:id/url_field"));
        browsers.add( new SupportedBrowserConfig("com.opera.mini.native", "com.opera.mini.native:id/url_field"));
        browsers.add( new SupportedBrowserConfig("com.mode.bok.ui", "com.mode.bok.ui:id/url_field"));

        //browsers.add( new SupportedBrowserConfig("com.google.android.youtube", "com.google.android.youtube:id/title"));

        /*browsers.add( new SupportedBrowserConfig("com.duckduckgo.mobile.android", "com.duckduckgo.mobile.android:id/omnibarTextInput"));
        browsers.add( new SupportedBrowserConfig("com.UCMobile.intl", "com.UCMobile.intl:id/url_bar", "com.UCMobile.intl:id/text_title", "com.UCMobile.intl:id/text_host"));
        browsers.add( new SupportedBrowserConfig("com.microsoft.emmx", "com.microsoft.emmx:id/url_bar"));*/
        return browsers;
    }
/*
    @NonNull
    private static List<BlackList> getBlackList() {
        List<BlackList> urls = new ArrayList<>();
        urls.add( new BlackList("facebook.com"));
        urls.add( new BlackList("twitter.com"));
        urls.add( new BlackList("instagram.com"));
        urls.add( new BlackList("youtube.com"));
        return urls;
    }*/
    private void getChild(AccessibilityNodeInfo info)
    {
        int i=info.getChildCount();
        for(int p=0;p<i;p++)
        {
            AccessibilityNodeInfo n=info.getChild(p);
            if(n!=null) {
                String strres = n.getViewIdResourceName();
                if (n.getText() != null) {
                    String txt = n.getText().toString();
                    Log.d("Track", strres + "  :  " + txt);
                }
                getChild(n);
            }
        }
    }
    private String captureUrl(AccessibilityNodeInfo info, SupportedBrowserConfig config) {

          getChild(info);
        List<AccessibilityNodeInfo> nodes = info.findAccessibilityNodeInfosByViewId(config.addressBarId);
        if (nodes == null || nodes.size() <= 0) {
            return null;
        }

        AccessibilityNodeInfo addressBarNodeInfo = nodes.get(0);
        String url = null;
        if (addressBarNodeInfo.getText() != null) {
            url = addressBarNodeInfo.getText().toString();
        }

        addressBarNodeInfo.recycle();
        return url;
    }

    @Override
    public void onInterrupt() {
    }
    @Override
    public void onServiceConnected() {
    }

   /* private void analyzeCapturedUrl(@NonNull String capturedUrl, @NonNull String browserPackage) {
        String redirectUrl = "https://www.google.com";
        if (capturedUrl.contains("facebook.com")) {
            performRedirect(redirectUrl, browserPackage);
        }
    }*/

    /** we just reopen the browser app with our redirect url using service context
     * We may use more complicated solution with invisible activity to send a simple intent to open the url */
    private void performRedirect(@NonNull String redirectUrl, @NonNull String browserPackage) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(redirectUrl));
            intent.setPackage(browserPackage);
            intent.putExtra(Browser.EXTRA_APPLICATION_ID, browserPackage);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
        catch(ActivityNotFoundException e) {
            // the expected browser is not installed
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(redirectUrl));
            startActivity(i);
        }
    }
    public static void onBrowserRecv(String browser, String capturedUrl)
    {
        try {
        MainActivity.webView.setWebViewClient(new WebViewClient());
        MainActivity.webView.setWebViewClient(new WebViewClient(){
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                    siteTitle = view.getTitle();
                    onBrowserRecv2(browser,siteTitle , capturedUrl);

            }
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

            }

        });
        MainActivity.webView.loadUrl(capturedUrl);

        }catch (Exception e){

        }
    }
    public static void onBrowserRecv2(String browser, String title, String capturedUrl)
    {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss", Locale.getDefault());
        String currentDateandTime = sdf.format(new Date());
      try {
        if (checkurl == true){
            ContentValues contentValues = new ContentValues();
            contentValues.put("browserName",browser);
            contentValues.put("pageTitle",title);
            contentValues.put("pageUrl",capturedUrl);
            contentValues.put("date",currentDateandTime);
            contentValues.put("isBlock","1");
            sqLiteDatabase = dBmain.getWritableDatabase();
            long recId = sqLiteDatabase.insert("urltable",null,contentValues);
            if (recId != -1){
                if (MainActivity.logined==true){
                    BlockUrlFragment.display();
                }
            }
        }else {
            ContentValues contentValues = new ContentValues();
            contentValues.put("browserName",browser);
            contentValues.put("pageTitle",title);
            contentValues.put("pageUrl",capturedUrl);
            contentValues.put("date",currentDateandTime);
            contentValues.put("isBlock","0");
            sqLiteDatabase = dBmain.getWritableDatabase();
            long recId = sqLiteDatabase.insert("urltable",null,contentValues);
            if (recId != -1){
                if (MainActivity.logined==true){
                    BlockUrlFragment.display();
                }
            }
        }
      }catch (Exception e){

      }
        }

}
