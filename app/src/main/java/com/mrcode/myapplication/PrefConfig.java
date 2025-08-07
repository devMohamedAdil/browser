package com.mrcode.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

public class PrefConfig {
    private SharedPreferences sharedPreferences;
    private Context context;

    public PrefConfig(Context context){
        this.context = context;
        sharedPreferences = context.getSharedPreferences(context.getString(R.string.pref_file),Context.MODE_PRIVATE);
    }

    public void writeRegisterStatus(boolean status){
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(context.getString(R.string.pref_register_status),status);
        editor.commit();
    }

    public boolean readRegisterStatus(){
        return sharedPreferences.getBoolean(context.getString(R.string.pref_register_status),false);
    }

    public void writeUserName(String username) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(context.getString(R.string.pref_user_name),username);
        editor.commit();
    }

    public String reedUserName() {
        return sharedPreferences.getString(context.getString(R.string.pref_user_name),"User");
    }
    public void writePhone(String phone) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(context.getString(R.string.pref_phone),phone);
        editor.commit();
    }

    public String reedPhone() {
        return sharedPreferences.getString(context.getString(R.string.pref_phone),"phone");
    }

}
