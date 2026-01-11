///*
// * Copyright 2021 Google LLC
// *
// * Licensed under the Apache License, Version 2.0 (the "License");
// * you may not use this file except in compliance with the License.
// * You may obtain a copy of the License at
// *
// *      https://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// */
//package com.sq.propsid.sakura.rumahsultan.sq_libs.sq_ads;
//
//import android.app.Activity;
//import android.app.Application;
//import android.app.Application.ActivityLifecycleCallbacks;
//import android.content.Context;
//import android.os.Bundle;
//import android.util.Log;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.lifecycle.Lifecycle.Event;
//import androidx.lifecycle.LifecycleObserver;
//import androidx.lifecycle.OnLifecycleEvent;
//import androidx.lifecycle.ProcessLifecycleOwner;
//import com.google.android.gms.ads.AdError;
//import com.google.android.gms.ads.AdRequest;
//import com.google.android.gms.ads.FullScreenContentCallback;
//import com.google.android.gms.ads.LoadAdError;
//import com.google.android.gms.ads.MobileAds;
//import com.google.android.gms.ads.appopen.AppOpenAd;
//import com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback;
//import com.google.android.gms.ads.initialization.InitializationStatus;
//import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
//import com.sq.propsid.sakura.rumahsultan.R;
//
//import java.util.Date;
//
///** Application class that initializes, loads and show ads when activities change states. */
//public class SQOpenAds extends Application
//    implements ActivityLifecycleCallbacks, LifecycleObserver {
//
//  private AppOpenAdManager appOpenAdManager;
//  private Activity currentActivity;
//  private static final String TAG = "MyApplication";
//
//  @Override
//  public void onCreate() {
//    super.onCreate();
//    this.registerActivityLifecycleCallbacks(this);
//
//    MobileAds.initialize(
//        this,
//        new OnInitializationCompleteListener() {
//          @Override
//          public void onInitializationComplete(
//              @NonNull InitializationStatus initializationStatus) {}
//        });
//
//    ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
//    appOpenAdManager = new AppOpenAdManager();
//  }
//
//  @OnLifecycleEvent(Event.ON_START)
//  protected void onMoveToForeground() {
//    appOpenAdManager.showAdIfAvailable(currentActivity);
//  }
//
//  @Override
//  public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}
//
//  @Override
//  public void onActivityStarted(@NonNull Activity activity) {
//    if (!appOpenAdManager.isShowingAd) {
//      currentActivity = activity;
//    }
//  }
//
//  @Override
//  public void onActivityResumed(@NonNull Activity activity) {}
//
//  @Override
//  public void onActivityPaused(@NonNull Activity activity) {}
//
//  @Override
//  public void onActivityStopped(@NonNull Activity activity) {}
//
//  @Override
//  public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}
//
//  @Override
//  public void onActivityDestroyed(@NonNull Activity activity) {}
//
//  public void showAdIfAvailable(
//      @NonNull Activity activity,
//      @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
//    appOpenAdManager.showAdIfAvailable(activity, onShowAdCompleteListener);
//  }
//
//  public interface OnShowAdCompleteListener {
//    void onShowAdComplete();
//  }
//
//  private class AppOpenAdManager {
//
//    private static final String LOG_TAG = "AppOpenAdManager";
//
//    private AppOpenAd appOpenAd = null;
//    private boolean isLoadingAd = false;
//    private boolean isShowingAd = false;
//
//    private long loadTime = 0;
//
//    public AppOpenAdManager() {}
//
//    private void loadAd(Context context) {
//      if (isLoadingAd || isAdAvailable() ) {
//        return;
//      }
//
//      isLoadingAd = true;
//      AdRequest request = new AdRequest.Builder().build();
//      AppOpenAd.load(
//          context,getResources().getString(R.string.sq_ads_open),
//          request,
//          AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
//          new AppOpenAdLoadCallback() {
//            @Override
//            public void onAdLoaded(AppOpenAd ad) {
//              appOpenAd = ad;
//              isLoadingAd = false;
//              loadTime = (new Date()).getTime();
//
//              Log.d(LOG_TAG, "onAdLoaded.");
//            }
//
//            @Override
//            public void onAdFailedToLoad(LoadAdError loadAdError) {
//              isLoadingAd = false;
//              Log.d(LOG_TAG, "onAdFailedToLoad: " + loadAdError.getMessage());
//            }
//          });
//    }
//
//    private boolean wasLoadTimeLessThanNHoursAgo(long numHours) {
//      long dateDifference = (new Date()).getTime() - loadTime;
//      long numMilliSecondsPerHour = 3600000;
//      return (dateDifference < (numMilliSecondsPerHour * numHours));
//    }
//
//    private boolean isAdAvailable() {
//      return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4);
//    }
//
//    private void showAdIfAvailable(@NonNull final Activity activity) {
//      showAdIfAvailable(
//          activity,
//          new OnShowAdCompleteListener() {
//            @Override
//            public void onShowAdComplete() {
//            }
//          });
//    }
//
//    private void showAdIfAvailable(
//        @NonNull final Activity activity,
//        @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
//      if (isShowingAd) {
//        Log.d(LOG_TAG, "The app open ad is already showing.");
//        return;
//      }
//
//      if (!isAdAvailable()) {
//        Log.d(LOG_TAG, "The app open ad is not ready yet.");
//        onShowAdCompleteListener.onShowAdComplete();
//        loadAd(activity);
//        return;
//      }
//
//      Log.d(LOG_TAG, "Will show ad.");
//
//      appOpenAd.setFullScreenContentCallback(
//          new FullScreenContentCallback() {
//            @Override
//            public void onAdDismissedFullScreenContent() {
//              appOpenAd = null;
//              isShowingAd = false;
//              Log.d(LOG_TAG, "onAdDismissedFullScreenContent.");
//              onShowAdCompleteListener.onShowAdComplete();
//              loadAd(activity);
//            }
//
//            @Override
//            public void onAdFailedToShowFullScreenContent(AdError adError) {
//              appOpenAd = null;
//              isShowingAd = false;
//
//              Log.d(LOG_TAG, "onAdFailedToShowFullScreenContent: " + adError.getMessage());
//              onShowAdCompleteListener.onShowAdComplete();
//              loadAd(activity);
//            }
//
//            @Override
//            public void onAdShowedFullScreenContent() {
//              Log.d(LOG_TAG, "onAdShowedFullScreenContent.");
//            }
//          });
//
//      isShowingAd = true;
//      appOpenAd.show(activity);
//    }
//  }
//}
