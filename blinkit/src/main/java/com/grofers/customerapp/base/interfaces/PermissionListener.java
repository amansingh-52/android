package com.grofers.customerapp.base.interfaces;

import androidx.core.app.ActivityCompat;

/**
 * Created by swaraj on 25/04/17.
 */

public interface PermissionListener extends ActivityCompat.OnRequestPermissionsResultCallback {

    void permissionGranted(int requestCode);

    void permissionDenied(int requestCode);

    void permissionDeniedNeverAskAgain(int requestCode);
}
