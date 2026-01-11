package com.sq.propsid.sakura.rumahsultan.sq_adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdView;
import com.sq.propsid.sakura.rumahsultan.R;
import com.sq.propsid.sakura.rumahsultan.databinding.ItemPropsAdsBinding;
import com.sq.propsid.sakura.rumahsultan.databinding.ItemPropsDetailBinding;
import com.sq.propsid.sakura.rumahsultan.sq_activity.SQDetailActivity;
import com.sq.propsid.sakura.rumahsultan.sq_libs.MyValues;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.PropsItemsItem;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class SQOtherAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{

    private static List<Object> recyclerviewList;
    private static Context context;

    public SQOtherAdapter(Context context, List<Object> recyclerviewList){
        this.context = context;
        this.recyclerviewList = recyclerviewList;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if(viewType == MyValues.ADVIEW_TYPE){
            return new AdsViewHolder(ItemPropsAdsBinding.inflate(LayoutInflater.from(parent.getContext()),parent, false));
        }else{
            return new ItemViewHolder(ItemPropsDetailBinding.inflate(LayoutInflater.from(parent.getContext()),parent, false));
        }
    }

    @Override
    public int getItemViewType(int position) {
        Object recyclerViewItem = recyclerviewList.get(position);
        if(recyclerViewItem instanceof AdView){
            return MyValues.ADVIEW_TYPE;
        }else{
            return MyValues.CONTENT_TYPE;
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {
        switch (holder.getItemViewType()) {
            case MyValues.ADVIEW_TYPE:
                try{
                    AdsViewHolder adsViewHolder = (AdsViewHolder) holder;
                    AdView adView = (AdView) recyclerviewList.get(position);
                    if (adsViewHolder.itemPropsAdsBinding.adBannerContainer.getChildCount() > 0) {
                        adsViewHolder.itemPropsAdsBinding.adBannerContainer.removeAllViews();
                    }
                    if (adView.getParent() != null) {
                        ((ViewGroup) adView.getParent()).removeView(adView);
                    }
                    adsViewHolder.itemPropsAdsBinding.adBannerContainer.addView(adView);
                }catch (Exception e){}
                break;
            case MyValues.CONTENT_TYPE:
                ItemViewHolder itemViewHolder = (ItemViewHolder) holder;
                PropsItemsItem data = (PropsItemsItem) recyclerviewList.get(position);

                Picasso.get()
                        .load(data.getPropsImage())
                        .placeholder(R.drawable.img_sq_props_placeholder)
                        .error(R.drawable.img_sq_props_placeholder)
                        .fit()
                        .centerCrop()
                        .into(itemViewHolder.itemPropsDetailBinding.propsImage);

                itemViewHolder.itemPropsDetailBinding.propsTitle.setText("Props ID " + data.getPropsTitle());
                itemViewHolder.itemPropsDetailBinding.getRoot().setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(context, SQDetailActivity.class);

                        intent.putExtra("props_image", data.getPropsImage());
                        intent.putExtra("props_title", data.getPropsTitle());
                        intent.putStringArrayListExtra("props_id", new ArrayList<String>(data.getPropsId()));

                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    }
                });

                itemViewHolder.itemPropsDetailBinding.btnGetId.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(context, SQDetailActivity.class);

                        intent.putExtra("props_image", data.getPropsImage());
                        intent.putExtra("props_title", data.getPropsTitle());
                        intent.putStringArrayListExtra("props_id", new ArrayList<String>(data.getPropsId()));

                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    }
                });
                break;
        }
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemCount() {
        return recyclerviewList.size();
    }

    public class AdsViewHolder extends RecyclerView.ViewHolder {
        private ItemPropsAdsBinding itemPropsAdsBinding;
        AdsViewHolder(ItemPropsAdsBinding binding) {
            super(binding.getRoot());
            itemPropsAdsBinding = binding;
        }
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder {
        private ItemPropsDetailBinding itemPropsDetailBinding;
        ItemViewHolder(ItemPropsDetailBinding binding) {
            super(binding.getRoot());
            itemPropsDetailBinding = binding;
        }
    }
}
