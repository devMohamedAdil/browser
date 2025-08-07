package com.mrcode.myapplication;

import android.content.Context;
import android.os.AsyncTask;
import android.os.StrictMode;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class SendSms {

    public static String apiKey = "apikey=" + "NDM3MTY1NDMzNTYzNzIzNjU4NTM3MzczNjI3MTZiNzE=";
    public static String message;
    public static String sender = "&sender=" + "Block Sites";
    public static String numbers;

    public SendSms(String url, String phone) {
        this.message = message = "&message=" + "Access to a blocked site: " + url;
        this.numbers ="&numbers=" + "00"+phone;
    }
    public void exsendSms(){
        new Send().execute();
    }

    private static class Send extends AsyncTask{
        @Override
        protected Object doInBackground(Object[] objects) {
            try {
                // Construct data
            /*String apiKey = "apikey=" + "NTEzNDQ5NmM0YTY2NDk3Njc0NDc0NjU3NWE0ZDZmNTQ=";
            String message = "&message=" + R.string.block + url;
            String sender = "&sender=" + "Block Sites";
            String numbers = "&numbers=" + phone;*/

                // Send data
                HttpURLConnection conn = (HttpURLConnection) new URL("https://api.txtlocal.com/send/?").openConnection();
                String data = apiKey + numbers + message + sender;
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Length", Integer.toString(data.length()));
                conn.getOutputStream().write(data.getBytes("UTF-8"));
                final BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                final StringBuffer stringBuffer = new StringBuffer();
                String line;
                while ((line = rd.readLine()) != null) {
                    //stringBuffer.append(line);
                    //Toast.makeText(context, R.string.succ_sms, Toast.LENGTH_SHORT).show();
                    Log.d("sendsms", "successefull " + line);
                }
                rd.close();

                //return stringBuffer.toString();
            } catch (Exception e) {
                Log.d("sendsms", "fail " + e);
//           System.out.println("Error SMS "+e);
//            return "Error "+e;
                //Toast.makeText(context, R.string.error_sms + ":"+e, Toast.LENGTH_SHORT).show();
            }
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            return null;
        }
    }

}
