package com.mrcode.myapplication;


import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import static com.mrcode.myapplication.MainActivity.prefConfig;

/**
 * A simple {@link Fragment} subclass.
 */
public class RegisterationFragment extends Fragment {
    //DB
    private static DBmain dBmain;
    EditText username, phone, password, repassword;
    Button sinup;
    TextView tryAgain;

    RegisterFromActivity registerFromActivity;

    public interface RegisterFromActivity{
        public void performRegister();
        public void performLogin(String username);
    }
    public RegisterationFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             final Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_registeration, container, false);
        MainActivity.floatingActionButton.setVisibility(View.GONE);
        dBmain = new DBmain(getActivity());
        username = rootView.findViewById(R.id.username);
        phone = rootView.findViewById(R.id.phone_num);
        password = rootView.findViewById(R.id.password);
        repassword = rootView.findViewById(R.id.repassword);
        tryAgain = rootView.findViewById(R.id.tryAgain);
        sinup = rootView.findViewById(R.id.btnRigister);

        sinup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String user = username.getText().toString();
                String phone_num = phone.getText().toString();
                String pass = password.getText().toString();
                String repass = repassword.getText().toString();
                if (TextUtils.isEmpty(username.getText().toString())||TextUtils.isEmpty(phone.getText().toString())||TextUtils.isEmpty(password.getText().toString())||TextUtils.isEmpty(repassword.getText().toString())){
                    AlertDialog.Builder alertDialog = new AlertDialog.Builder(getContext());
                    alertDialog.setMessage(getString(R.string.complete2));
                    alertDialog.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alertDialog.show();
                }else {
                    if (pass.equals(repass)){
                        Boolean checkuser = dBmain.checkusername(user);
                        if (checkuser == false){
                            Boolean insert = dBmain.insertData(user,pass,phone_num);
                            if (insert == true){
                                Toast.makeText(getContext(), R.string.regisersuccess, Toast.LENGTH_SHORT).show();
                                // go to main page
                                MainActivity.logined = true;
                                MainActivity.prefConfig.writeRegisterStatus(true);
                                prefConfig.writeUserName(user);
                                prefConfig.writePhone(phone_num);
                                registerFromActivity.performLogin(user);
                            }else {
                                Toast.makeText(getContext(), R.string.regfail, Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            Toast.makeText(getContext(), R.string.userexist, Toast.LENGTH_SHORT).show();
                        }

                    }else {
                        tryAgain.setVisibility(View.VISIBLE);
                        tryAgain.setText(getString(R.string.passwordmatch));
                    }
                }
            }
        });


        return rootView;
    }


    @Override
    public void onResume() {
        super.onResume();
    }
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        Activity activity = (Activity) context;
        registerFromActivity = (RegisterFromActivity) activity;
    }
}
