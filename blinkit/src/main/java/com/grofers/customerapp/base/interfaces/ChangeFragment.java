package com.grofers.customerapp.base.interfaces;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Created by amandeep on 11/14/14.
 *
 * <p> This interface is basically used for controlling different fragments from a central place
 * such as from an {@link android.app.Activity} or a {@link Fragment}
 * Controlling {@link Fragment} or {@link android.app.Activity}
 * need to implement this interface</p>
 *
 */
public interface ChangeFragment
{
    /**
     * <b> This function is used to load a particular {@link Fragment} from the
     * controlling {@link android.app.Activity} or {@link Fragment} </b>
     *
     * @param bundle is the data to be passed to {@link Fragment}
     * @param fragmentId is the id that identifies, which {@link Fragment} is to be loaded
     * @param tag is the tag that is attached to fragment which is to be loaded
     */
    void loadFragment(@Nullable Bundle bundle, int fragmentId, @Nullable String tag);
}
