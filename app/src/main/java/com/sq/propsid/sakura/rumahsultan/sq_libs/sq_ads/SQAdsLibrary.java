package com.sq.propsid.sakura.rumahsultan.sq_libs.sq_ads;

import android.app.Activity;
import android.content.Context;
import android.text.format.DateFormat;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.sq.propsid.sakura.rumahsultan.R;
import com.sq.propsid.sakura.rumahsultan.sq_libs.MyValues;
import com.sq.propsid.sakura.rumahsultan.sq_libs.DataPreferences;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class SQAdsLibrary {

    private Context context;
    private List<Integer> adsPosition = new ArrayList<>();
    private Date date = new Date();
    private long keywordTime = date.getTime() / 1000L;
    private DataPreferences dataPreferences;

    static InterstitialAd myInterstitialAd;
    static RewardedAd myRewardedAd;

    public SQAdsLibrary(Context context){
        super();
        this.context = context;
    }

    public AdRequest.Builder setupAdRequestBuilder(){
        AdRequest.Builder adRequest = new AdRequest.Builder();
        List<String> keyword;
        //String[] keyword;

        if(keywordTime%2==0){
            keyword = Arrays.asList(context.getResources().getStringArray(R.array.sq_app_keyword_1));
            Collections.shuffle(keyword);
        }else{
            keyword = Arrays.asList(context.getResources().getStringArray(R.array.sq_app_keyword_2));
            Collections.shuffle(keyword);
        }

        for(int i=0; i < keyword.size(); i++){
            adRequest.addKeyword(keyword.get(i));
        }
        return adRequest;
    }

    public void myInitMyAds(){
        MobileAds.initialize(context, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {}
        });
    }

    public List<Object> myFeedAds(List<Object> ObJectDataList, int index_ads, int item_ads){
        adsPosition.clear();
        for (int i = index_ads; i < ObJectDataList.size(); i += item_ads) {
            final AdView adView = new AdView(context);
            adView.setAdSize(myAdaptiveAdSize(true));
            adView.setAdUnitId(context.getResources().getString(R.string.sq_ads_banner_feed));
            ObJectDataList.add(i, adView);
            adsPosition.add(i);
        }

        if (!adsPosition.isEmpty()) {
            for (int x = 0; x < adsPosition.size(); x++) {
                loadMyFeedAds(ObJectDataList, adsPosition.get(x));
            }
        }
        return ObJectDataList;
    }

    private void loadMyFeedAds(List<Object> dataList, final int index){
        if (index >= dataList.size()) {return;}

        Object item = dataList.get(index);
        if (!(item instanceof AdView)) {}

        final AdView adView = (AdView) item;

        adView.setAdListener(
                new AdListener() {
                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {}
                });

        dataPreferences = new DataPreferences(context);
        if(dataPreferences.getPrefBoolean(MyValues.SQ_SET_KEYWORD)){
            adView.loadAd(setupAdRequestBuilder().build());
        }else{
            adView.loadAd(new AdRequest.Builder().build());
        }
    }

    private AdSize myAdaptiveAdSize(Boolean sizeLarge) {
        Activity activity = (Activity) context;
        Display display = activity.getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);
        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;
        int adWidth = (int) (widthPixels / density);
        if(sizeLarge){
            return AdSize.getInlineAdaptiveBannerAdSize(adWidth, 250);
        }else{
            return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth);
        }
    }

    public void myBannerAds(FrameLayout adContainer, Boolean bottomAds){
        AdView adView = new AdView(context);

        if(bottomAds){
            adView.setAdUnitId(context.getResources().getString(R.string.sq_ads_banner_bottom));
            AdSize adSize = myAdaptiveAdSize(false);
            adView.setAdSize(adSize);
        }else{
            adView.setAdUnitId(context.getResources().getString(R.string.sq_ads_banner_detail));
            AdSize adSize = myAdaptiveAdSize(true);
            adView.setAdSize(adSize);
        }

        adContainer.removeAllViews();
        adContainer.addView(adView);

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull @NotNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                adContainer.setVisibility(View.GONE);
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                adContainer.setVisibility(View.VISIBLE);
            }
        });

        dataPreferences = new DataPreferences(context);
        if(dataPreferences.getPrefBoolean(MyValues.SQ_SET_KEYWORD)){
            adView.loadAd(setupAdRequestBuilder().build());
        }else{
            adView.loadAd(new AdRequest.Builder().build());
        }
    }

    public void createInterstitial(){
        dataPreferences = new DataPreferences(context);
        AdRequest adRequest;
        if(dataPreferences.getPrefBoolean(MyValues.SQ_SET_KEYWORD)){
            adRequest = setupAdRequestBuilder().build();
        }else{
            adRequest = new AdRequest.Builder().build();
        }
        InterstitialAd.load(context,context.getResources().getString(R.string.sq_ads_interstitial),
                adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        myInterstitialAd = interstitialAd;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        myInterstitialAd = null;
                    }
                });
    }

    public InterstitialAd loadInterstitialAd(){
        return myInterstitialAd;
    }

    public void createReward(){
        dataPreferences = new DataPreferences(context);
        String userRewardDate = dataPreferences.getPrefString(MyValues.REWARD_SHOW);
        String currentRewardDate = DateFormat.format("yyyy.MM.dd", date).toString();

        AdRequest adRequest;

        myRewardedAd = null;

        if(dataPreferences.getPrefBoolean(MyValues.SQ_SET_KEYWORD)){
            adRequest = setupAdRequestBuilder().build();
        }else{
            adRequest = new AdRequest.Builder().build();
        }

        if(!userRewardDate.equals(currentRewardDate)){

            //Log.e("XXX", "Reward First");

            RewardedAd.load(context, context.getResources().getString(R.string.sq_ads_reward_first),
                    adRequest, new RewardedAdLoadCallback() {
                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                            myRewardedAd = null;
                        }

                        @Override
                        public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                            myRewardedAd = rewardedAd;
                        }
                    });
        }else{

            //Log.e("XXX", "Reward Other");


            RewardedAd.load(context, context.getResources().getString(R.string.sq_ads_reward_other),
                    adRequest, new RewardedAdLoadCallback() {
                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                            myRewardedAd = null;
                        }

                        @Override
                        public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                            myRewardedAd = rewardedAd;
                        }
                    });
        }

    }

    public RewardedAd loadRewardAds(){
        return myRewardedAd;
    }
}
