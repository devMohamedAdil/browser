package com.mrcode.myapplication;


import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

/**
 * A simple {@link Fragment} subclass.
 */
public class AddSiteFragment extends Fragment {
    //DB
    private static DBmain dBmain;
    private static EditText editName;
    private static Button submit, edit;
    private static SQLiteDatabase sqLiteDatabase;
    ListView listView;
    String []urlSite;
    int []id;
    int id1 = 0;

    public AddSiteFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             final Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.add_site_fragment, container, false);
        MainActivity.floatingActionButton.setVisibility(View.GONE);
        dBmain = new DBmain(getActivity());
        editName = rootView.findViewById(R.id.editname);
        submit = rootView.findViewById(R.id.btn_submit);
        edit = rootView.findViewById(R.id.btn_edit);
        listView = rootView.findViewById(R.id.listview);
        getData();
        clear();
        display();

        return rootView;
    }

    private void display() {
        sqLiteDatabase = dBmain.getReadableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from sitelist",null);
        if (cursor.getCount()>0){
            id = new int[cursor.getCount()];
            urlSite = new String[cursor.getCount()];
            int i = 0;
            while (cursor.moveToNext()){
                id[i] = cursor.getInt(0);
                urlSite[i] = cursor.getString(1);
                i++;
            }
            CustomAdapter adapter = new CustomAdapter();
            listView.setAdapter(adapter);
        }
    }

    private void clear() {
        editName.setText("");
    }

    private void getData() {
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (TextUtils.isEmpty(editName.getText().toString())){
                    AlertDialog.Builder alertDialog = new AlertDialog.Builder(getContext());
                    alertDialog.setMessage(getString(R.string.complete));
                    alertDialog.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alertDialog.show();
                }else {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("urlSite",editName.getText().toString());
                    sqLiteDatabase = dBmain.getWritableDatabase();
                    long recId = sqLiteDatabase.insert("sitelist",null,contentValues);
                    if (recId != -1){
                        Toast.makeText(getContext(), R.string.succadd, Toast.LENGTH_SHORT).show();
                        display();
                        clear();
                    }else{
                        Toast.makeText(getContext(), R.string.erradd, Toast.LENGTH_SHORT).show();
                    }
                }

            }
        });

        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (TextUtils.isEmpty(editName.getText().toString())){
                    AlertDialog.Builder alertDialog = new AlertDialog.Builder(getContext());
                    alertDialog.setMessage(getString(R.string.complete));
                    alertDialog.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alertDialog.show();
                }else{
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("urlSite",editName.getText().toString());
                    sqLiteDatabase = dBmain.getWritableDatabase();
                    long recId = sqLiteDatabase.update("sitelist",contentValues,"id="+id1,null);
                    if (recId != -1){
                        Toast.makeText(getContext(), "Data updated successfully", Toast.LENGTH_SHORT).show();
                        display();
                        submit.setVisibility(View.VISIBLE);
                        edit.setVisibility(View.GONE);
                        clear();
                    }else{
                        Toast.makeText(getContext(), "Something wrong try again", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    @Override
    public void onResume() {
        display();
        super.onResume();
    }

    private class CustomAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return urlSite.length;
        }

        @Override
        public Object getItem(int i) {
            return null;
        }

        @Override
        public long getItemId(int i) {
            return 0;
        }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            TextView textName;
            ImageView imgEdit,imgDelete;
            view  = LayoutInflater.from(getContext()).inflate(R.layout.list_item2,viewGroup,false);
            textName = view.findViewById(R.id.txt_name);
            imgEdit = view.findViewById(R.id.icon_edit);
            imgDelete = view.findViewById(R.id.icon_delete);
            textName.setText(urlSite[i]);
            imgEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    editName.setText(urlSite[i]);
                    editName.setFocusableInTouchMode(true);
                    id1 = id[i];
                    edit.setVisibility(View.VISIBLE);
                    submit.setVisibility(View.GONE);
                }
            });
            imgDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    sqLiteDatabase = dBmain.getWritableDatabase();
                    long recd = sqLiteDatabase.delete("sitelist","id="+id[i],null);
                    if (recd != -1){
                        Toast.makeText(getContext(), "Data Delete successfully", Toast.LENGTH_SHORT).show();
                        AddSiteFragment addSiteFragment = new AddSiteFragment();


                        addSiteFragment.display();
                    }else{
                        Toast.makeText(getContext(), "Something wrong try again", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            return view;
        }

    }

}
