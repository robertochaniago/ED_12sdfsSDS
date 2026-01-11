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
import com.sq.propsid.sakura.rumahsultan.databinding.ItemPropsLoadingBinding;
import com.sq.propsid.sakura.rumahsultan.sq_activity.SQDetailActivity;
import com.sq.propsid.sakura.rumahsultan.sq_activity.SQMainActivity;
import com.sq.propsid.sakura.rumahsultan.sq_libs.MyValues;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.PropsItemsItem;
import com.sq.propsid.sakura.rumahsultan.sq_login.ui.login.LoginActivity;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class SQMainAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{

    private static List<Object> recyclerviewList;
    private static Context context;

    public SQMainAdapter(Context context, List<Object> recyclerviewList){
        this.context = context;
        this.recyclerviewList = recyclerviewList;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if(viewType == MyValues.ADVIEW_TYPE){
            return new AdsViewHolder(ItemPropsAdsBinding.inflate(LayoutInflater.from(parent.getContext()),parent, false));
        }else if(viewType == MyValues.LOADING_TYPE){
            return new LoadingViewHolder(ItemPropsLoadingBinding.inflate(LayoutInflater.from(parent.getContext()),parent, false));
        }else{
            return new ItemViewHolder(ItemPropsDetailBinding.inflate(LayoutInflater.from(parent.getContext()),parent, false));
        }
    }

    @Override
    public int getItemViewType(int position) {
        Object recyclerViewItem = recyclerviewList.get(position);
        if(recyclerViewItem instanceof AdView){
            return MyValues.ADVIEW_TYPE;
        }else if(recyclerViewItem.equals(true) || recyclerViewItem.equals(false)){
            return MyValues.LOADING_TYPE;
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
            case MyValues.LOADING_TYPE:
                LoadingViewHolder loadingViewHolder = (LoadingViewHolder) holder;
                Object recyclerViewItem = recyclerviewList.get(position);
                if(recyclerViewItem.equals(true)){
                    loadingViewHolder.itemPropsLoadingBinding.progressBarItem.setVisibility(View.VISIBLE);
                    loadingViewHolder.itemPropsLoadingBinding.btnTryItem.setVisibility(View.GONE);
                }else{
                    loadingViewHolder.itemPropsLoadingBinding.progressBarItem.setVisibility(View.GONE);
                    loadingViewHolder.itemPropsLoadingBinding.btnTryItem.setVisibility(View.VISIBLE);
                    loadingViewHolder.itemPropsLoadingBinding.btnTryItem.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if(context instanceof SQMainActivity){
                                ((SQMainActivity)context).loadMoreData(false);
                            }
                        }
                    });
                }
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
                        if(data.getPropsImage().contains("Purchase SQ Login")){
                            Intent intent = new Intent(context, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);
                        }else{
                            Intent intent = new Intent(context, SQDetailActivity.class);

                            intent.putExtra("props_image", data.getPropsImage());
                            intent.putExtra("props_title", data.getPropsTitle());
                            intent.putStringArrayListExtra("props_id", new ArrayList<String>(data.getPropsId()));

                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);
                        }
                    }
                });

                itemViewHolder.itemPropsDetailBinding.btnGetId.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if(data.getPropsImage().contains("Purchase SQ Login")){
                            Intent intent = new Intent(context, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);
                        }else{
                            Intent intent = new Intent(context, SQDetailActivity.class);

                            intent.putExtra("props_image", data.getPropsImage());
                            intent.putExtra("props_title", data.getPropsTitle());
                            intent.putStringArrayListExtra("props_id", new ArrayList<String>(data.getPropsId()));

                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);
                        }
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

    public class LoadingViewHolder extends RecyclerView.ViewHolder {
        private ItemPropsLoadingBinding itemPropsLoadingBinding;
        LoadingViewHolder(ItemPropsLoadingBinding binding) {
            super(binding.getRoot());
            itemPropsLoadingBinding = binding;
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
