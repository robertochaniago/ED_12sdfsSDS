package com.sq.propsid.sakura.rumahsultan.sq_activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.format.DateFormat;
import android.view.View;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.sq.propsid.sakura.rumahsultan.R;
import com.sq.propsid.sakura.rumahsultan.databinding.ActivitySqDetailBinding;
import com.sq.propsid.sakura.rumahsultan.sq_adapter.SQIDAdapter;
import com.sq.propsid.sakura.rumahsultan.sq_adapter.SQOtherAdapter;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_ads.SQAdsLibrary;
import com.sq.propsid.sakura.rumahsultan.sq_libs.ItemFeedDecoration;
import com.sq.propsid.sakura.rumahsultan.sq_libs.MyValues;
import com.sq.propsid.sakura.rumahsultan.sq_libs.DataPreferences;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.SQEndpoint;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.SQRetrofit;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.SQPropsDataResponse;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SQDetailActivity extends AppCompatActivity {
    private Activity activity = SQDetailActivity.this;
    private ActivitySqDetailBinding binding;
    private View view;

    private Intent intent;
    private Bundle extras;

    private DataPreferences dataPreferences;
    private StorageReference storageReference;
    private SQEndpoint SQEndpoint;
    private SQAdsLibrary SQAdsLibrary;

    private ArrayList<String> propsFilePathOther = new ArrayList<>();
    private List<Object> dataPropsIDOther = new ArrayList<>();
    private RecyclerView.Adapter<RecyclerView.ViewHolder> idAdapter;
    private RecyclerView.Adapter<RecyclerView.ViewHolder> otherIdAdapter;

    private Date date = Calendar.getInstance().getTime();
    private String currentRewardDate, userRewardDate;
    private RewardedAd myRewardedAd;
    private InterstitialAd myInterstitialAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySqDetailBinding.inflate(getLayoutInflater());
        view = binding.getRoot();
        setContentView(view);

        initFirstProcess();
        try{
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    initUserRewardAds();
                }
            }, 2000);
        }catch (Exception e){initUserRewardAds();}
    }

    private void initFirstProcess(){
        dataPreferences = new DataPreferences(activity);
        SQEndpoint = SQRetrofit.getRetrofit(activity)
                .create(SQEndpoint.class);
        SQAdsLibrary = new SQAdsLibrary(activity);

        SQAdsLibrary.myInitMyAds();
        myInterstitialAd = SQAdsLibrary.loadInterstitialAd();
        myRewardedAd = SQAdsLibrary.loadRewardAds();

        intent = getIntent();
        extras = intent.getExtras();

        LinearLayoutManager layoutManagerID = new LinearLayoutManager(activity);
        binding.includePropsDetail.includeSubPropsid.recyclerviewId.setLayoutManager(layoutManagerID);
        binding.includePropsDetail.includeSubPropsid.recyclerviewId.setHasFixedSize(true);
        binding.includePropsDetail.includeSubPropsid.recyclerviewId.addItemDecoration(new ItemFeedDecoration(20));

        LinearLayoutManager layoutManagerOther = new LinearLayoutManager(activity);
        binding.includePropsDetail.recyclerviewOther.setLayoutManager(layoutManagerOther);
        binding.includePropsDetail.recyclerviewOther.setHasFixedSize(true);
        binding.includePropsDetail.recyclerviewOther.addItemDecoration(new ItemFeedDecoration(20));

        userRewardDate = dataPreferences.getPrefString(MyValues.REWARD_SHOW);
        currentRewardDate = DateFormat.format("yyyy.MM.dd", date).toString();
    }

    private void initUserRewardAds(){
        if(!userRewardDate.equals(currentRewardDate) && myRewardedAd == null){
            SQAdsLibrary.createReward();
        }
        initInterstitialAds();
    }

    private void initInterstitialAds(){
        if(!dataPreferences.getPrefBoolean(MyValues.INTERS_SHOW)){
            loadInterstitialAd();
        }else{
            dataPreferences.setPrefBoolean(MyValues.INTERS_SHOW, false);
            setRewardContent();
        }
    }

    public void loadInterstitialAd() {
        if(myInterstitialAd != null){
            dataPreferences.setPrefBoolean(MyValues.INTERS_SHOW, true);
            myInterstitialAd.show(activity);
            myInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();
                    myInterstitialAd = null;
                    SQAdsLibrary.createInterstitial();
                    setRewardContent();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                    dataPreferences.setPrefBoolean(MyValues.INTERS_SHOW, false);
                    myInterstitialAd = null;
                    SQAdsLibrary.createInterstitial();
                    setRewardContent();
                }
            });
        }else{
            dataPreferences.setPrefBoolean(MyValues.INTERS_SHOW, false);
            myInterstitialAd = null;
            SQAdsLibrary.createInterstitial();
            setRewardContent();
        }
    }

    private void setRewardContent(){
        binding.includeProgress.getRoot().setVisibility(View.GONE);
        binding.includePropsDetail.getRoot().setVisibility(View.VISIBLE);
        if(myRewardedAd != null && !userRewardDate.equals(currentRewardDate)){
            binding.includePropsDetail.includeSubPropsid.getRoot().setVisibility(View.GONE);
            binding.includePropsDetail.includeSubReward.getRoot().setVisibility(View.VISIBLE);
            showPropsID();
        }else{
            if(myRewardedAd != null &&
                    !dataPreferences.getPrefBoolean(extras.getString("props_title"))){
                binding.includePropsDetail.includeSubPropsid.getRoot().setVisibility(View.GONE);
                binding.includePropsDetail.includeSubReward.getRoot().setVisibility(View.VISIBLE);
            }else{
                binding.includePropsDetail.includeSubPropsid.getRoot().setVisibility(View.VISIBLE);
                binding.includePropsDetail.includeSubReward.getRoot().setVisibility(View.GONE);
            }
            showPropsID();
        }
        setActionButton();
    }

    private void showPropsID(){
        binding.includePropsDetail.includeSubPropsid.textTitle.setText("Props ID "+extras.getString("props_title"));
        Picasso.get()
                .load(extras.getString("props_image"))
                .placeholder(R.drawable.img_sq_props_placeholder)
                .error(R.drawable.img_sq_props_placeholder)
                .fit()
                .centerCrop()
                .into(binding.includePropsDetail.propsImageDetail);

        SQAdsLibrary.myBannerAds(binding.includePropsDetail.adBannerNative, false);

        idAdapter = new SQIDAdapter(activity, extras.getStringArrayList("props_id"));
        binding.includePropsDetail.includeSubPropsid.recyclerviewId.setAdapter(idAdapter);
        idAdapter.notifyDataSetChanged();

        initFilesJSON();
    }

    private void initFilesJSON(){
        propsFilePathOther.addAll(new ArrayList<>(dataPreferences.getPrefStringSet("main_props_path")));
        propsFilePathOther.addAll(new ArrayList<>(dataPreferences.getPrefStringSet("other_props_path")));
        Collections.shuffle(propsFilePathOther);
        processFileData(0);
    }

    private void processFileData(int file_position){
        storageReference = FirebaseStorage.getInstance().getReference(propsFilePathOther.get(file_position));
        storageReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                String myUrl = uri.toString().replace(MyValues.SQ_BASE_URL,"");
                getDataFromFile(myUrl);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
            }
        });
    }

    private void getDataFromFile(String fileURL){
        Call<SQPropsDataResponse> call = SQEndpoint.getPropsIDDataJSON(fileURL);
        call.enqueue(new Callback<SQPropsDataResponse>() {
            @Override
            public void onResponse(Call<SQPropsDataResponse> call, Response<SQPropsDataResponse> response) {
                if(response.isSuccessful()){
                    List<Object> randomPropsID = new ArrayList<>();
                    randomPropsID.addAll(response.body().getPropsItems());
                    Collections.shuffle(randomPropsID);
                    dataPropsIDOther.addAll(randomPropsID);
                    randomPropsID.clear();
//                    if(myPreferences.getPrefInt(MyConstant.FEED_DETAIL) > 0){
//                        myAdsLibrary.myFeedAds(dataPropsIDOther, 4,
//                                myPreferences.getPrefInt(MyConstant.FEED_DETAIL));
//                    }
                    loadPropsIDOther();
                }
            }

            @Override
            public void onFailure(Call<SQPropsDataResponse> call, Throwable t) {
            }
        });
    }

    private void loadPropsIDOther() {
        binding.includePropsDetail.recyclerviewOther.setVisibility(View.VISIBLE);
        otherIdAdapter = new SQOtherAdapter(activity, dataPropsIDOther);
        binding.includePropsDetail.recyclerviewOther.setAdapter(otherIdAdapter);
        otherIdAdapter.notifyDataSetChanged();
        //SQAdsLibrary.myBannerAds(binding.adBannerContainer, true);
    }

    private void setActionButton(){
        binding.includePropsDetail.includeSubReward.btnUnlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                myRewardedAd.show(activity, new OnUserEarnedRewardListener() {
                    @Override
                    public void onUserEarnedReward(@androidx.annotation.NonNull RewardItem rewardItem) {
                        binding.includePropsDetail.includeSubReward.getRoot().setVisibility(View.GONE);
                        binding.includePropsDetail.includeSubPropsid.getRoot().setVisibility(View.VISIBLE);
                        dataPreferences.setPrefString(MyValues.REWARD_SHOW, currentRewardDate);
                        dataPreferences.setPrefBoolean(extras.getString("props_title"), true);
                    }
                });
                SQAdsLibrary.createReward();
            }
        });

        binding.includePropsDetail.includeSubPropsid.btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent myIntent = new Intent(Intent.ACTION_SEND);
                myIntent.setType("text/plain");
                String body = "Props ID " + extras.getString("props_title") +"\n\n" +
                        arrayToString() +
                        "\n" + getResources().getString(R.string.app_url);
                String sub = "PROPS ID FOR SAKURA SCHOOL SIMULATOR";
                myIntent.putExtra(Intent.EXTRA_SUBJECT,sub);
                myIntent.putExtra(Intent.EXTRA_TEXT,body);
                startActivity(Intent.createChooser(myIntent, "Share Using"));
            }
        });

        binding.includePropsDetail.includeSubPropsid.btnHow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse(getResources().getString(R.string.how_url)));
                startActivity(browserIntent);
            }
        });
    }

    private String arrayToString(){
        String myString = "";
        for (int i=0; i < extras.getStringArrayList("props_id").size(); i++){
            myString = myString + extras.getStringArrayList("props_id").get(i) + "\n";
        }
        return myString;
    }
}