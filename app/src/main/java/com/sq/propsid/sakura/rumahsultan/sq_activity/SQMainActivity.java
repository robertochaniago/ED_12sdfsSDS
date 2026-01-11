package com.sq.propsid.sakura.rumahsultan.sq_activity;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageReference;
import com.sq.propsid.sakura.rumahsultan.databinding.ActivitySqMainBinding;
import com.sq.propsid.sakura.rumahsultan.sq_adapter.SQMainAdapter;
import com.sq.propsid.sakura.rumahsultan.sq_libs.sq_ads.SQAdsLibrary;
import com.sq.propsid.sakura.rumahsultan.sq_libs.CloseDialog;
import com.sq.propsid.sakura.rumahsultan.sq_libs.ItemFeedDecoration;
import com.sq.propsid.sakura.rumahsultan.sq_libs.MyValues;
import com.sq.propsid.sakura.rumahsultan.sq_libs.DataPreferences;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.SQEndpoint;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.SQRetrofit;
import com.sq.propsid.sakura.rumahsultan.sq_libs.network.SQPropsDataResponse;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SQMainActivity extends AppCompatActivity {
    private Activity activity = SQMainActivity.this;
    private ActivitySqMainBinding binding;
    private View view;

    private Set<String> stringSetPreference = new HashSet<String>();
    private ArrayList<String> stringFileName = new ArrayList<>();
    private ArrayList<String> propsFilePath = new ArrayList<>();
    private List<Object> dataPropsID = new ArrayList<>();
    private RecyclerView.Adapter<RecyclerView.ViewHolder> myDataAdapter;
    private Boolean isFirstLoad = true, isLoading = false;
    private int position_data = 0, ads_position = 1;

    private StorageReference storageReference;
    private SQEndpoint SQEndpoint;
    private DataPreferences dataPreferences;
    private SQAdsLibrary SQAdsLibrary;
    private CloseDialog closeDialog;
    private ConsentInformation consentInformation;
    private ConsentForm consentForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        binding = ActivitySqMainBinding.inflate(getLayoutInflater());
        view = binding.getRoot();
        setContentView(view);

        setSQConsent();

        binding.includeError.btnTry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                position_data = 0;
                stringSetPreference.clear();
                propsFilePath.clear();
                binding.includeError.getRoot().setVisibility(View.GONE);
                binding.includeProgress.getRoot().setVisibility(View.VISIBLE);

                getFilePath(true);
            }
        });
        getOnBackPressedDispatcher().addCallback( this, onBackPressedCallback );
    }

    OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback( true ) {
        @Override
        public void handleOnBackPressed() {
            try {
                closeDialog.dialogShow(activity);
            }catch (Exception e){
                finish();
            }
        }
    };

    private void setSQConsent(){
        ConsentRequestParameters params = new ConsentRequestParameters
                .Builder()
                .setTagForUnderAgeOfConsent(false)
                .build();

        consentInformation = UserMessagingPlatform.getConsentInformation(this);
        consentInformation.requestConsentInfoUpdate(
                this,
                params,
                new ConsentInformation.OnConsentInfoUpdateSuccessListener() {
                    @Override
                    public void onConsentInfoUpdateSuccess() {
                        loadSQForm();
                    }
                },
                new ConsentInformation.OnConsentInfoUpdateFailureListener() {
                    @Override
                    public void onConsentInfoUpdateFailure(FormError formError) {
                        getFirebaseConfiguration();
                    }
                });
    }

    public void loadSQForm() {
        UserMessagingPlatform.loadConsentForm(
                this,
                new UserMessagingPlatform.OnConsentFormLoadSuccessListener() {
                    @Override
                    public void onConsentFormLoadSuccess(ConsentForm consentForm) {
                        SQMainActivity.this.consentForm = consentForm;
                        if (consentInformation.getConsentStatus() == ConsentInformation.ConsentStatus.REQUIRED) {
                            consentForm.show(
                                    SQMainActivity.this,
                                    new ConsentForm.OnConsentFormDismissedListener() {
                                        @Override
                                        public void onConsentFormDismissed(@Nullable FormError formError) {
                                            if (consentInformation.getConsentStatus() == ConsentInformation.ConsentStatus.OBTAINED) {
                                                getFirebaseConfiguration();
                                            }
                                            loadSQForm();
                                        }
                                    });
                        }else{
                            getFirebaseConfiguration();
                        }
                    }
                },
                new UserMessagingPlatform.OnConsentFormLoadFailureListener() {
                    @Override
                    public void onConsentFormLoadFailure(FormError formError) {
                        getFirebaseConfiguration();
                    }
                }
        );
    }

    private void getFirebaseConfiguration(){
        dataPreferences = new DataPreferences(activity);
        FirebaseDatabase DB = FirebaseDatabase.getInstance();
        DatabaseReference myDBRef = DB.getReference();
        myDBRef.child("sq_sakura_config").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataPreferences.setPrefInt(MyValues.SQ_FEED_HOME,
                        snapshot.child("sq_feed_ads_home").getValue(Integer.class));
                dataPreferences.setPrefInt(MyValues.SQ_FEED_DETAIL,
                        snapshot.child("sq_feed_ads_detail").getValue(Integer.class));
                dataPreferences.setPrefBoolean(MyValues.SQ_SET_KEYWORD,
                        snapshot.child("sq_ads_keyword").getValue(Boolean.class));

//                myPreferences.setPrefInt(MyConstant.FEED_HOME, 0);
//                myPreferences.setPrefInt(MyConstant.FEED_DETAIL, 0);
//                myPreferences.setPrefBoolean(MyConstant.SET_KEYWORD, true);

                initialize();
                getFilePath(true);
                setupRecyclerviewScroll();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dataPreferences.setPrefInt(MyValues.SQ_FEED_HOME,  0);
                dataPreferences.setPrefInt(MyValues.SQ_FEED_DETAIL, 0);
                dataPreferences.setPrefBoolean(MyValues.SQ_SET_KEYWORD, false);

                initialize();
                getFilePath(true);
                setupRecyclerviewScroll();
            }
        });
    }

    private void initialize(){
        dataPreferences = new DataPreferences(activity);
        SQEndpoint = SQRetrofit.getRetrofit(activity)
                .create(SQEndpoint.class);
        SQAdsLibrary = new SQAdsLibrary(activity);
        closeDialog = new CloseDialog();

        SQAdsLibrary.myInitMyAds();
        SQAdsLibrary.createInterstitial();
        SQAdsLibrary.createReward();

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(activity);
        binding.includeMain.mainRecyclerview.setLayoutManager(linearLayoutManager);
        binding.includeMain.mainRecyclerview.setHasFixedSize(true);
        binding.includeMain.mainRecyclerview.addItemDecoration(new ItemFeedDecoration(20));
    }

    private void getFilePath(Boolean firstData){
        if(firstData){
            stringFileName.clear();
            storageReference = FirebaseStorage.getInstance().getReference().child(MyValues.SQ_DIR).child(MyValues.SQ_PACKAGE);
        }else{
            storageReference = FirebaseStorage.getInstance().getReference().child(MyValues.SQ_DIR).child(MyValues.SQ_OTHER_DIR);
        }
        stringSetPreference.clear();

        storageReference.listAll().addOnSuccessListener(new OnSuccessListener<ListResult>() {
            @Override
            public void onSuccess(ListResult listResult) {
                for (StorageReference item : listResult.getItems()) {
                    if(!stringFileName.contains(item.getName())){
                        stringSetPreference.add(item.getPath());
                        stringFileName.add(item.getName());
                    }
                }
                if(firstData){
                    dataPreferences.setPrefStringSet("main_props_path", stringSetPreference);
                    getFilePath(false);
                }else{
                    dataPreferences.setPrefStringSet("other_props_path", stringSetPreference);
                    initFileData();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                if(isFirstLoad){
                    binding.includeProgress.getRoot().setVisibility(View.GONE);
                    binding.includeError.getRoot().setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void initFileData(){
        propsFilePath.addAll(new ArrayList<>(dataPreferences.getPrefStringSet("main_props_path")));

        ArrayList randomOtherFile = new ArrayList<>();
        randomOtherFile.addAll(new ArrayList<>(dataPreferences.getPrefStringSet("other_props_path")));
        Collections.shuffle(randomOtherFile);
        propsFilePath.addAll(randomOtherFile);
        randomOtherFile.clear();

        processFileData(position_data);
    }

    private void processFileData(int file_position){
        storageReference = FirebaseStorage.getInstance().getReference(propsFilePath.get(file_position));
        storageReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                String myUrl = uri.toString().replace(MyValues.SQ_BASE_URL,"");
                getDataFromFile(myUrl);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                if(isFirstLoad){
                    binding.includeProgress.getRoot().setVisibility(View.GONE);
                    binding.includeError.getRoot().setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void getDataFromFile(String fileURL){
        Call<SQPropsDataResponse> call = SQEndpoint.getPropsIDDataJSON(fileURL);
        call.enqueue(new Callback<SQPropsDataResponse>() {
            @Override
            public void onResponse(Call<SQPropsDataResponse> call, Response<SQPropsDataResponse> response) {
                if(response.isSuccessful()){

                    if (!dataPropsID.isEmpty() && (dataPropsID.get(dataPropsID.size() - 1).equals(true) ||
                            dataPropsID.get(dataPropsID.size() - 1).equals(false))) {
                        dataPropsID.remove(dataPropsID.size() - 1);
                        myDataAdapter.notifyItemRemoved(dataPropsID.size());
                    }

                    if(!isFirstLoad){
                        ads_position = dataPropsID.size() + 1;
                    }

                    List<Object> randomPropsID = new ArrayList<>();
                    randomPropsID.addAll(response.body().getPropsItems());
                    Collections.shuffle(randomPropsID);
                    dataPropsID.addAll(randomPropsID);
                    randomPropsID.clear();

                    if(!isFirstLoad && dataPreferences.getPrefInt(MyValues.SQ_FEED_HOME) > 0){
                        SQAdsLibrary.myFeedAds(dataPropsID,ads_position,
                                dataPreferences.getPrefInt(MyValues.SQ_FEED_HOME));
                    }

                    loadPropsID();
                }else{
                    if(isFirstLoad){
                        binding.includeProgress.getRoot().setVisibility(View.GONE);
                        binding.includeError.getRoot().setVisibility(View.VISIBLE);
                    }else{
                        tryLoadFromAdapter();
                    }
                }
            }

            @Override
            public void onFailure(Call<SQPropsDataResponse> call, Throwable t) {
                if(isFirstLoad){
                    binding.includeProgress.getRoot().setVisibility(View.GONE);
                    binding.includeError.getRoot().setVisibility(View.VISIBLE);
                }else{
                    tryLoadFromAdapter();
                }
            }
        });
    }

    private void loadPropsID() {
        if(isFirstLoad){
            binding.includeProgress.getRoot().setVisibility(View.GONE);
            binding.includeMain.getRoot().setVisibility(View.VISIBLE);

            myDataAdapter = new SQMainAdapter(activity, dataPropsID);
            binding.includeMain.mainRecyclerview.setAdapter(myDataAdapter);
            isFirstLoad = false;
            SQAdsLibrary.myBannerAds(binding.includeMain.adBannerContainer, true);
        }
        myDataAdapter.notifyDataSetChanged();
        isLoading = false;
    }

    private void setupRecyclerviewScroll() {
        binding.includeMain.mainRecyclerview.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull @NotNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull @NotNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager linearLayoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (!isLoading) {
                    if (linearLayoutManager != null && position_data < (propsFilePath.size()-1)
                            && linearLayoutManager.findLastCompletelyVisibleItemPosition()
                            == dataPropsID.size() - 1) {
                        loadMoreData(true);
                        isLoading=true;
                    }
                }
            }
        });
    }

    public void loadMoreData(Boolean status){
        if(status){position_data = position_data + 1;}
        if(dataPropsID.get(dataPropsID.size()-1).equals(false)){
            dataPropsID.set(dataPropsID.size()-1, true);
            myDataAdapter.notifyItemChanged(dataPropsID.size() - 1);
        }else{
            dataPropsID.add(true);
            myDataAdapter.notifyItemInserted(dataPropsID.size()-1);
            binding.includeMain.mainRecyclerview.scrollToPosition(dataPropsID.size()-1);
        }

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                processFileData(position_data);
            }
        }, 2000);
    }

    private void tryLoadFromAdapter(){
        if(dataPropsID.get(dataPropsID.size()-1).equals(true)){
            dataPropsID.set(dataPropsID.size()-1, false);
            myDataAdapter.notifyItemChanged(dataPropsID.size() - 1);
        }else{
            dataPropsID.add(false);
            myDataAdapter.notifyItemInserted(dataPropsID.size()-1);
            binding.includeMain.mainRecyclerview.scrollToPosition(dataPropsID.size()-1);
        }
    }
}
