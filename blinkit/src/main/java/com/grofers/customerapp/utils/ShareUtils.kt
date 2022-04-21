package com.grofers.customerapp.utils

import android.content.Context
import android.content.Intent
import com.grofers.customerapp.R

import com.grofers.customerapp.common.CommonLib

const val SHARER_DIALOG_TITLE = "Share with:"

class ShareUtils {

    companion object {
//
//        fun shareText(
//            context: Context,
//            shareMessage: String,
//            sharerDialogTitle: String,
//            packageName: String,
//            fallbackEnabled: Boolean
//        ) {
//            val intent = Intent()
//            val packagePresent = CommonLib.isPackageInstalled(packageName, context)
//
//            intent.action = Intent.ACTION_SEND
//            intent.putExtra(Intent.EXTRA_TEXT, shareMessage)
//            intent.type = "text/plain"
//            if (packagePresent) {
//                intent.setPackage(packageName)
//            }
//
//            if (TextUtils.isEmpty(packageName) || (!packagePresent && fallbackEnabled) || packagePresent) {
//                context.startActivity(Intent.createChooser(intent, sharerDialogTitle))
//            }
//        }
//
//        fun shareOnSocialMedia(
//            context: Context,
//            platform: String?,
//            socialShareData: SocialShareData,
//            fallbackEnabled: Boolean = false
//        ) {
//
//            when (platform) {
//                CommonLib.PLATFORM_FACEBOOK -> shareOnFacebook(
//                    context,
//                    socialShareData,
//                    fallbackEnabled = fallbackEnabled
//                )
//
//                CommonLib.PLATFORM_WHATSAPP -> shareOnWhatsapp(context, socialShareData)
//
//                CommonLib.PLATFORM_DEFAULT -> shareOnIntentChooser(context, socialShareData, false)
//
//                else -> shareOnIntentChooser(context, socialShareData)
//            }
//        }

//        fun shareOnFacebook(
//            activity: Context,
//            socialShareData: SocialShareData,
//            sharerDialogTitle: String? = SHARER_DIALOG_TITLE,
//            fallbackEnabled: Boolean = false
//        ) {
//            val isFbInstalled = CommonLib.isPackageInstalled(
//                StringUtils.getString(
//                    activity,
//                    R.string.package_name_facebook_app
//                ), activity
//            )
//
//            if (isFbInstalled && activity is BaseActivity) {
//                if (!TextUtils.isEmpty(socialShareData.image)) {
//                    loadImage(socialShareData.image!!, object : BitmapCallback {
//                        override fun onBitmapLoaded(bitmap: Bitmap) {
//                            val sharePhoto = SharePhoto.Builder().setBitmap(bitmap)
//                                .setCaption(socialShareData.message).build()
//                            val sharePhotoContent =
//                                SharePhotoContent.Builder().addPhoto(sharePhoto).build()
//                            getFacebookShareDialog(activity).show(sharePhotoContent)
//                        }
//                    })
//                } else {
//                    val shareLinkContent = ShareLinkContent.Builder()
//                        .setQuote(socialShareData.message)
//                        .setContentUrl(Uri.parse(socialShareData.link))
//                        .build()
//                    getFacebookShareDialog(activity).show(shareLinkContent)
//                }
//            } else {
//                if (fallbackEnabled) {
//                    shareOnIntentChooser(activity, socialShareData, true, null, sharerDialogTitle)
//                } else {
//                    CustomToastView.makeText(
//                        activity,
//                        "Please install Facebook app first",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            }
//        }
//
//        private fun getFacebookShareDialog(activity: BaseActivity): ShareDialog {
//
//            val callbackManager = activity.callbackManager
//            val shareDialog = ShareDialog(activity)
//
//            shareDialog.registerCallback(callbackManager, object : FacebookCallback<Sharer.Result> {
//                override fun onSuccess(result: Sharer.Result?) {
//                    var postId: String? = null
//                    if (result != null && !TextUtils.isEmpty(result.postId))
//                        postId = result.postId
//                    activity.publishSocialShareEvent(CommonLib.PLATFORM_FACEBOOK, postId)
//                }
//
//                override fun onCancel() {
//                    CustomToastView.makeText(
//                        activity,
//                        "Please post on your feed",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//
//                override fun onError(error: FacebookException?) {
//                    CustomToastView.makeText(activity, "Sharing failed", Toast.LENGTH_SHORT).show()
//                }
//
//            })
//
//            return shareDialog
//        }

//        fun shareOnWhatsapp(
//            context: Context,
//            socialShareData: SocialShareData,
//            sharerDialogTitle: String? = SHARER_DIALOG_TITLE
//        ) {
//            shareOnIntentChooser(
//                context,
//                socialShareData,
//                true,
//                StringUtils.getString(context, R.string.package_name_whatsapp),
//                sharerDialogTitle
//            )
//        }
//
//        fun shareOnIntentChooser(
//            context: Context,
//            socialShareData: SocialShareData,
//            preferMediaOverText: Boolean = true,
//            packageName: String? = null,
//            sharerDialogTitle: String? = SHARER_DIALOG_TITLE
//        ) {
//
//            val intent = Intent()
//            intent.action = Intent.ACTION_SEND
//            intent.putExtra(
//                Intent.EXTRA_TEXT,
//                combineMessageAndUrl(socialShareData.message, socialShareData.link)
//            )
//
//            val isPackageInstalled = CommonLib.isPackageInstalled(packageName, context)
//
//            if (isPackageInstalled) {
//                intent.setPackage(packageName)
//            }
//
//            if ((isPackageInstalled || preferMediaOverText) && !TextUtils.isEmpty(socialShareData.image)) {
//                loadImage(socialShareData.image!!, object : BitmapCallback {
//                    override fun onBitmapLoaded(bitmap: Bitmap) {
//                        intent.type = "image/jpeg"
//                        intent.putExtra(Intent.EXTRA_STREAM, getLocaImageUri(context, bitmap))
//                        context.startActivity(Intent.createChooser(intent, sharerDialogTitle))
//                    }
//                })
//            } else {
//                intent.type = "text/plain"
//                context.startActivity(Intent.createChooser(intent, sharerDialogTitle))
//            }
//        }
//
//        private fun loadImage(image: String, bitmapCallback: BitmapCallback) {
//            Clade.get(GrofersApplication.getContext()).load(image, object : ImageLoadingListener {
//                override fun onImageLoaded(bitmap: Bitmap?) {
//                    if (bitmap != null) {
//                        bitmapCallback.onBitmapLoaded(bitmap)
//                    }
//                }
//
//                override fun onLoadFailed(e: Exception?) {
//                }
//            })
//        }
//
//        private fun getLocaImageUri(context: Context, bitmap: Bitmap): Uri {
//            return FileUtils.saveImage(context, bitmap)
//        }
//
//        private fun combineMessageAndUrl(message: String?, link: String?): String {
//            if (!TextUtils.isEmpty(link) && !TextUtils.isEmpty(message)) {
//                return message + "\n" + link
//            } else if (!TextUtils.isEmpty(link)) {
//                return link!!
//            } else if (!TextUtils.isEmpty(message)) {
//                return message!!
//            }
//            return ""
//        }

        @JvmStatic
        fun shareApp(context: Context) {
            val appPackageName: String = context.packageName
            val message = context.getString(
                R.string.share_app_message,
                CommonLib.PLAY_STORE_URL + appPackageName
            )
            val share = Intent(Intent.ACTION_SEND)
            share.type = "text/plain"
            share.putExtra(Intent.EXTRA_TEXT, message)
            context.startActivity(Intent.createChooser(share, "Share using"))
        }
    }
}
