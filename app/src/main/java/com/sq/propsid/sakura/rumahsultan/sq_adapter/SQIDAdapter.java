package com.sq.propsid.sakura.rumahsultan.sq_adapter;

import static android.content.Context.CLIPBOARD_SERVICE;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.sq.propsid.sakura.rumahsultan.databinding.ItemPropsIdBinding;

import java.util.List;

public class SQIDAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{

    private static List<String> recyclerviewList;
    private static Context context;

    public SQIDAdapter(Context context, List<String> recyclerviewList){
        this.context = context;
        this.recyclerviewList = recyclerviewList;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ItemViewHolder(ItemPropsIdBinding.inflate(LayoutInflater.from(parent.getContext()),
                parent, false));
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        String myPropsID = recyclerviewList.get(position).trim();
        ItemViewHolder itemViewHolder = (ItemViewHolder) holder;
        itemViewHolder.itemPropsIdBinding.textPropsId.setText(myPropsID);
        itemViewHolder.itemPropsIdBinding.btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    ClipboardManager clipboard = (ClipboardManager)context.getSystemService(CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("Props ID", myPropsID);
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(context, "Copy Successfully", Toast.LENGTH_SHORT).show();
                }catch (Exception e){
                    Toast.makeText(context, "Copy Failed", Toast.LENGTH_SHORT).show();
                    Toast.makeText(context, "Try again !!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemCount() {
        return recyclerviewList.size();
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder {
        private ItemPropsIdBinding itemPropsIdBinding;
        ItemViewHolder(ItemPropsIdBinding binding) {
            super(binding.getRoot());
            itemPropsIdBinding = binding;
        }
    }
}
