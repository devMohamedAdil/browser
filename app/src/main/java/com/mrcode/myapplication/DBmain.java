package com.mrcode.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class DBmain extends SQLiteOpenHelper {
    public static final String user = "create table users(username text primary key,phone text,password text)";
    public static final String sql = "create table sitelist(id integer primary key,urlSite text)";
    public static final String url = "create table urltable(id integer primary key,browserName text,pageTitle text,pageUrl text,date text,isBlock text)";
    public DBmain(@Nullable Context context) {
        super(context, "BlockSiteDB", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

        sqLiteDatabase.execSQL(user);
        sqLiteDatabase.execSQL(sql);
        sqLiteDatabase.execSQL(url);

    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        String user = "drop table if exists users";
        sqLiteDatabase.execSQL(user);
        String sql = "drop table if exists sitelist";
        sqLiteDatabase.execSQL(sql);
        String url = "drop table if exists urltable";
        sqLiteDatabase.execSQL(url);
        onCreate(sqLiteDatabase);
    }

    // insert users data
    public boolean insertData(String username, String password, String phone){
        SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username",username);
        contentValues.put("phone",phone);
        contentValues.put("password",password);
        long result = sqLiteDatabase.insert("users", null,contentValues);
        if (result != -1){
           return true;
        }else {
            return false;
        }
    }
    // check username
    public Boolean checkusername(String username){
        SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from users where username = ?",new String[]{username});
        if (cursor.getCount() > 0){
            return true;
        }else {
            return false;
        }
    }
    // check username and password
    public Boolean checkusernamepassword(String username, String password){
        SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from users where username = ? and password = ?",new String[]{username,password});
        if (cursor.getCount() > 0){
            return true;
        }else {
            return false;
        }
    }
    // Delete All Data
    public Boolean deleteAllData(){
        SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
        long result = sqLiteDatabase.delete("urltable", null,null);
        if (result != -1){
            return true;
        }else {
            return false;
        }
    }
}
