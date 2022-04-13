/*
 * Copyright 2015 Amandeep Anguralla
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.grofers.customerapp.common.views.clickhandler;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

/**
 * The interface Notice dialog listener.
 */
public interface NoticeDialogListener
{
    /**
     * On dialog positive click.
     *
     * @param dialog the dialog fragment
     * @param bundle is the bundle to be passed
     * @param id the id for callback
     */
    void onDialogPositiveClick(@NonNull DialogFragment dialog, @Nullable Bundle bundle, int id);

    /**
     * On dialog negative click.
     *
     * @param dialog the dialog fragment
     * @param bundle is the bundle to be passed
     * @param id the id for callback
     */
    void onDialogNegativeClick(@NonNull DialogFragment dialog, @Nullable Bundle bundle, int id);

    /**
     * On dialog neutral click.
     *
     * @param dialog the dialog fragment
     * @param bundle is the bundle to be passed
     * @param id the id for callback
     */
    void onDialogNeutralClick(@NonNull DialogFragment dialog, @Nullable Bundle bundle, int id);


    /**
     * On dialog dismiss.
     *
     * @param dialog the dialog fragment
     * @param bundle the data to be passed
     * @param id the id for callback
     */
    void onDialogDismiss(@NonNull DialogFragment dialog, @Nullable Bundle bundle, int id);
}
