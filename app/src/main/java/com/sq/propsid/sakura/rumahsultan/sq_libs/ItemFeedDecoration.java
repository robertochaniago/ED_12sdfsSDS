package com.sq.propsid.sakura.rumahsultan.sq_libs;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class ItemFeedDecoration extends RecyclerView.ItemDecoration {
    private int space;

    public ItemFeedDecoration(int space) {
        this.space = space;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view,RecyclerView parent, RecyclerView.State state) {
        outRect.bottom = space;
    }
}
