package com.sq.propsid.sakura.rumahsultan.sq_libs;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashSet;
import java.util.Set;

public class DataPreferences {

    private Context context;
    private SharedPreferences myPref;

    public DataPreferences(Context context){
        super();
        this.context = context;
    }

    public int getPrefInt(String prefType){
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        int prefInt =  myPref.getInt(prefType, 0);
        return prefInt;
    }

    public void setPrefInt(String prefType, int prefVal){
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        SharedPreferences.Editor editor = myPref.edit();
        editor.putInt(prefType, prefVal);
        editor.commit();
    }

    public String getPrefString(String prefType){
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        String prefString =  myPref.getString(prefType, "DEFAULT");
        return prefString;
    }

    public void setPrefString(String prefType, String prefVal){
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        SharedPreferences.Editor editor = myPref.edit();
        editor.putString(prefType, prefVal);
        editor.commit();
    }

    public Set<String> getPrefStringSet(String prefType){
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        Set<String> prefString =  myPref.getStringSet(prefType, null);
        return prefString;
    }

    public void setPrefStringSet(String prefType, Set<String> prefVal){
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        SharedPreferences.Editor editor = myPref.edit();

        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<>();
        linkedHashSet.addAll(prefVal);

        editor.putStringSet(prefType, linkedHashSet);
        editor.commit();
    }

    public Boolean getPrefBoolean(String prefType){
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        Boolean prefBoolean = myPref.getBoolean(prefType, false);
        return prefBoolean;
    }

    public void setPrefBoolean(String prefType, Boolean prefVal) {
        myPref = context.getSharedPreferences(MyValues.SQ_PREFERENCES, MODE_PRIVATE);
        SharedPreferences.Editor editor = myPref.edit();
        editor.putBoolean(prefType, prefVal);
        editor.commit();
    }
}
