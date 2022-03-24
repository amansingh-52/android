package com.grofers.customerapp.customclickhandlers.debouncedclicklistener;


import androidx.annotation.NonNull;
import android.view.View;

import com.grofers.customerapp.interfaces.OnClickAnalyticsCallback;
import com.grofers.customerapp.models.product.Product;
import com.grofers.customerapp.utils.CommonLib;

public class ProductClickListener extends AbstractDebouncedOnClickListener {

    private Product product;

    private ProductClickListener(@NonNull ClickEventType clickEventType, OnClickAnalyticsCallback onClickAnalyticsCallback) {
        super(clickEventType, onClickAnalyticsCallback);
    }

    private ProductClickListener(long threshold, @NonNull ClickEventType clickEventType, OnClickAnalyticsCallback onClickAnalyticsCallback) {
        super(threshold, clickEventType, onClickAnalyticsCallback);
    }

    public ProductClickListener(Product product, ClickEventType clickEventType, OnClickAnalyticsCallback onClickAnalyticsCallback) {
        super(clickEventType, onClickAnalyticsCallback);
        this.product = product;
    }

    @Override
    public void onDebouncedClick(View view) {
        //Override it in Anonymous Inner Class
    }

    @Override
    public final void onClick(View view) {
        if (!CommonLib.shouldShowProductPopup(product.getProductPopupId())) {
            super.onClick(view);
        }
    }
}
