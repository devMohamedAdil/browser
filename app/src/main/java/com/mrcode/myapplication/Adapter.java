package com.mrcode.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;


public class Adapter extends RecyclerView.Adapter<Adapter.MyViewHolder> {

    private ArrayList bName, pTitle, pUrl, pDate, pisBloked;
    private Context context;
    private RecyclerViewClickListener mListener;


    public Adapter(ArrayList bName, ArrayList pTitle, ArrayList pUrl, ArrayList pDate, ArrayList pisBloked, RecyclerViewClickListener listener) {
        /*this.pagesLists = pagesLists;
        this.pagesListsFilter = pagesLists;*/
        this.context = context;
        this.bName = bName;
        this.pTitle = pTitle;
        this.pUrl = pUrl;
        this.pDate = pDate;
        this.pisBloked = pisBloked;
        this.mListener = listener;

    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item, parent, false);
        return new MyViewHolder(view, mListener);
    }

    @SuppressLint({"CheckResult", "ResourceAsColor"})
    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {
        holder.mBrowserTitle.setText(String.valueOf(bName.get(position)));
        holder.mTitle.setText(String.valueOf(pTitle.get(position)));
        holder.mUrl.setText(String.valueOf(pUrl.get(position)));
        holder.mDate.setText(String.valueOf(pDate.get(position)));
       //if (String.valueOf(pUrl.get(position)).contains("google.com")){
        if (String.valueOf(pisBloked.get(position)).equals("0")){
            holder.mUrl.setTextColor(R.color.red);
        }
    }

    @Override
    public int getItemCount() {
        return pUrl.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView mBrowserTitle, mTitle, mUrl, mDate;
        private RelativeLayout mRowContainer;
        private RecyclerViewClickListener mListener;

        public MyViewHolder(View itemView, RecyclerViewClickListener listener) {
            super(itemView);
            mBrowserTitle = itemView.findViewById(R.id.browser_title);
            mTitle = itemView.findViewById(R.id.title);
            mUrl = itemView.findViewById(R.id.url);
            mDate = itemView.findViewById(R.id.date);
            mRowContainer = itemView.findViewById(R.id.row_container);

            mListener = listener;
            mRowContainer.setOnClickListener(this);

        }

        @Override
        public void onClick(View view) {
            mListener.onRowClick(mRowContainer, getAdapterPosition());
        }
    }
    public interface RecyclerViewClickListener {
        void onRowClick(View view, int position);
    }
}
