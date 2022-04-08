package com.grofers.customerapp.ui.overlay;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class NitroOverlayType {

    @IntDef({OverlaySizeType.FULL_SCREEN, OverlaySizeType.RECYCLER_VIEW_ITEM,
            OverlaySizeType.RECYCLER_VIEW_ITEM_FILL, OverlaySizeType.MINI, OverlaySizeType.FULL_SCREEN_NO_BOUNDS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface OverlaySizeType {
        int FULL_SCREEN = 1;
        int RECYCLER_VIEW_ITEM = 2;
        int RECYCLER_VIEW_ITEM_FILL = 3;
        int MINI = 4;
        int FULL_SCREEN_NO_BOUNDS = 5;
    }

    @IntDef({OverlayType.NO_CONTENT_VIEW, OverlayType.PROGRESS_VIEW, OverlayType.NONE, OverlayType.SHIMMER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface OverlayType {
        int NONE = 0;
        int NO_CONTENT_VIEW = 1;
        int PROGRESS_VIEW = 2;
        int SHIMMER = 3;
    }

    @IntDef({ProgressBarType.MINI, ProgressBarType.DEFAULT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProgressBarType {
        int MINI = 0;
        int DEFAULT = 1;
    }
}
