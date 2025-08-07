package com.mrcode.myapplication;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.StrictMode;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.ActionMode;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebBackForwardList;
import android.webkit.WebHistoryItem;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity implements LoginFragment.LoginFromActivity, RegisterationFragment.RegisterFromActivity{
    // NavigationView;
    public DrawerLayout drawerLayout;
    public ActionBarDrawerToggle mToggle;
    NavigationView navigationView;
    private TextView mUser , mPhone;

    public static WebView webView;
    //private TextView mStatus;
    private Button btnSet;
    public static String strLogs="";
    public static String browserTitle="";
    public static PrefConfig prefConfig;
    public static FloatingActionButton floatingActionButton;
    public static boolean logined = false;
    DBmain db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //intialize PrefConfig
        prefConfig = new PrefConfig(this);
        if (savedInstanceState != null) {
            return;
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        navigationView = (NavigationView) findViewById(R.id.navigationView);
        db = new DBmain(MainActivity.this);

        webView = findViewById(R.id.webviews);
        btnSet = (Button) findViewById(R.id.button);
       // mStatus=(TextView)findViewById(R.id.textView);
        btnSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                //   Uri uri = Uri.fromParts("package", getPackageName()+"/"+getPackageName()+".NotificationListener", null);
                //  intent.setData(uri);
                startActivity(intent);
            }
        });

        DoInit();

        if (prefConfig.readRegisterStatus()){
            getSupportFragmentManager().beginTransaction().replace(R.id.mainLayout, new LoginFragment()).commit();

        }else {
            getSupportFragmentManager().beginTransaction().replace(R.id.mainLayout, new RegisterationFragment()).commit();
        }
        //NavigationView
        drawerLayout = (DrawerLayout) findViewById(R.id.drawer);
        mToggle = new ActionBarDrawerToggle(this,drawerLayout,R.string.open,R.string.close);
        drawerLayout.addDrawerListener(mToggle);
        mToggle.syncState();

        View v = navigationView.inflateHeaderView(R.layout.header_layout);
        mUser = v.findViewById(R.id.headeruser);
        mPhone = v.findViewById(R.id.headerphone);
        mUser.setText(prefConfig.reedUserName());
        mPhone.setText("+"+prefConfig.reedPhone());
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                if (logined == true) {
                Fragment fragment = null;
                switch (menuItem.getItemId()) {
                    case R.id.home:
                        drawerLayout.closeDrawers();
                        fragment = new BlockUrlFragment();
                        menuItem.setCheckable(false);
                        break;
                    case R.id.addcase:
                        drawerLayout.closeDrawers();
                        fragment = new AddSiteFragment();
                        menuItem.setCheckable(false);
                        break;
                    case R.id.delteAll:
                        try {
                            drawerLayout.closeDrawers();
                            Boolean delete = db.deleteAllData();
                            if (delete == true){
                                Toast.makeText(MainActivity.this, R.string.succdel, Toast.LENGTH_SHORT).show();
                            }else {
                                Toast.makeText(MainActivity.this, R.string.errdel, Toast.LENGTH_SHORT).show();
                            }
                            BlockUrlFragment.display();
                            menuItem.setCheckable(false);
                        }catch (Exception e){

                        }
                        return true;
                }
                getSupportFragmentManager().beginTransaction().replace(R.id.mainLayout, fragment).addToBackStack(null).commit();
                }
                return true;
            }
        });

        floatingActionButton = findViewById(R.id.add_fab);
        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getSupportFragmentManager().beginTransaction().replace(R.id.mainLayout, new AddSiteFragment()).addToBackStack(null).commit();
            }
        });


    }


    void DoInit()
    {
        boolean bset = isAccessibilitySettingsOn(this);
        if (bset == true)
        {
            btnSet.setEnabled(false);
            btnSet.setVisibility(View.GONE);
           // mStatus.setText("Permission Granted");
        }
        else
        {
            btnSet.setEnabled(true);
            btnSet.setVisibility(View.VISIBLE);
            //mStatus.setText("Permission Pending");
        }
    }
    @Override
    protected void onResume() {
        if(logined == true) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }else{
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
        logined=false;

        DoInit();

        super.onResume();
    }
    @Override
    public void onActionModeFinished(ActionMode mode) {
        logined=false;
        super.onActionModeFinished(mode);
    }

    private boolean isAccessibilitySettingsOn(Context mContext) {
        int accessibilityEnabled = 0;
        final String service = getPackageName() + "/" + LogUrlService.class.getCanonicalName();
        try {
            accessibilityEnabled = Settings.Secure.getInt(
                    mContext.getApplicationContext().getContentResolver(),
                    android.provider.Settings.Secure.ACCESSIBILITY_ENABLED);
        } catch (Settings.SettingNotFoundException e) {
        }
        TextUtils.SimpleStringSplitter mStringColonSplitter = new TextUtils.SimpleStringSplitter(':');

        if (accessibilityEnabled == 1) {
            String settingValue = Settings.Secure.getString(
                    mContext.getApplicationContext().getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (settingValue != null) {
                mStringColonSplitter.setString(settingValue);
                while (mStringColonSplitter.hasNext()) {
                    String accessibilityService = mStringColonSplitter.next();

                    if (accessibilityService.equalsIgnoreCase(service)) {
                        return true;
                    }
                }
            }
        } else {
        }

        return false;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if(mToggle.onOptionsItemSelected(item)){
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void performRegister() {
        getSupportFragmentManager().beginTransaction().replace(R.id.mainLayout, new RegisterationFragment()).addToBackStack(null).commit();
    }

    @Override
    public void performLogin(String username) {
        prefConfig.writeUserName(username);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportFragmentManager().beginTransaction().replace(R.id.mainLayout, new BlockUrlFragment()).commit();
    }

}