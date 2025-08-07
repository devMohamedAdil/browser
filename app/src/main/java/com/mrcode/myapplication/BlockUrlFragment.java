package com.mrcode.myapplication;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


/**
 * A simple {@link Fragment} subclass.
 */
public class BlockUrlFragment extends Fragment{
    //DB
    private static DBmain dBmain;
    private static SQLiteDatabase sqLiteDatabase;
    ListView listView;
    String []browserName;
    String []pageTitle;
    String []pageUrl;
    String []date;
    static int []id;
    int id1 = 0;
    //RecyclerView
    private static RecyclerView recyclerView;
    private RecyclerView.LayoutManager layoutManager;
    private static Adapter adapter;
    static Adapter.RecyclerViewClickListener listener;
    static ArrayList<String> bName;
    static ArrayList<String> pTitle;
    static ArrayList<String> pUrl;
    static ArrayList<String> pDate;
    static ArrayList<String> pisBlocked;
    public static WebView webView;
    //public static String browserTitle="";
    public static String strLogs="";

    public BlockUrlFragment() {
        // Required empty public constructor
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             final Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.block_fragment,container,false);
        MainActivity.floatingActionButton.setVisibility(View.VISIBLE);
        dBmain = new DBmain(getContext());
        MainActivity.floatingActionButton.setVisibility(View.VISIBLE);

        listView = rootView.findViewById(R.id.listview);
        recyclerView = rootView.findViewById(R.id.block_recyclerView);
        layoutManager = new LinearLayoutManager(getActivity());
        recyclerView.setLayoutManager(layoutManager);
        listener = new Adapter.RecyclerViewClickListener() {
            @Override
            public void onRowClick(View view, int position) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(pUrl.get(position))));
            }
        };
        display();
       return rootView;
    }
    public static void display() {
        try {
            bName = new ArrayList<>();
            pTitle = new ArrayList<>();
            pUrl = new ArrayList<>();
            pDate = new ArrayList<>();
            pisBlocked = new ArrayList<>();
        sqLiteDatabase = dBmain.getReadableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from urltable",null);
        if (cursor.getCount()>0){
            id = new int[cursor.getCount()];
            int i = 0;
            while (cursor.moveToNext()){
                bName.add(cursor.getString(1));
                pTitle.add(cursor.getString(2));
                pUrl.add(cursor.getString(3));
                pDate.add(cursor.getString(4));
                pisBlocked.add(cursor.getString(5));
                i++;

            }
            adapter = new Adapter(bName,pTitle,pUrl,pDate,pisBlocked,listener);
            recyclerView.setAdapter(adapter);
            adapter.notifyDataSetChanged();
        }
        }catch (Exception e){

        }
    }

    @Override
    public void onResume() {
        super.onResume();
        display();

    }

}
