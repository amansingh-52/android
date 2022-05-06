package com.grofers.customerapp.core.logger

import com.grofers.customerapp.common.CommonLib.Priority.PriorityConstants
import com.google.firebase.crashlytics.FirebaseCrashlytics
import android.annotation.SuppressLint
import android.util.Log
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.CommonLib.Priority
import timber.log.Timber
import java.lang.Exception

object Log {
    private const val shouldLogOnFabric =
        "alpha" == BuildConfig.BUILD_TYPE || "release" == BuildConfig.BUILD_TYPE

    /**
     * Function used to log exception
     *
     * @param tag       is the tag for message
     * @param exception is the exception to be logged
     * @param priority  is the priority of the logging defined by [class][com.grofers.customerapp.utils.CommonLib.Priority]
     */
    fun e(tag: String?, exception: Throwable, @PriorityConstants priority: Int) {
        when (priority) {
            Priority.VERY_HIGH, Priority.HIGH -> if (!shouldLogOnFabric) {
                if (exception.message != null) {
                    Timber.e(exception, exception.message)
                }
            } else {
                try {
                    FirebaseCrashlytics.getInstance().recordException(exception)
                } catch (e: Exception) {
                }
            }
            Priority.MEDIUM, Priority.LOW, Priority.VERY_LOW -> if (!shouldLogOnFabric) Log.e(
                tag,
                exception.message,
                exception
            )
            else -> if (!shouldLogOnFabric) Log.e(tag, exception.message, exception)
        }
    }

    /**
     * Method to log Errors from application
     *
     * @param tag      is the tag for message
     * @param error    is the error message to be logged
     * @param priority is the priority of the logging defined by [class][com.grofers.customerapp.utils.CommonLib.Priority]
     */
    fun e(tag: String?, error: String?, @PriorityConstants priority: Int) {
        if (error != null && error.trim().isNotEmpty()) {
            when (priority) {
                Priority.VERY_HIGH, Priority.HIGH -> if (!shouldLogOnFabric) Log.e(
                    tag,
                    error
                ) else {
                    FirebaseCrashlytics.getInstance().log(error)
                }
                Priority.MEDIUM, Priority.LOW, Priority.VERY_LOW -> if (!shouldLogOnFabric) Log.e(
                    tag,
                    error
                )
                else -> if (!shouldLogOnFabric) Log.e(tag, error)
            }
        }
    }

    /**
     * Method to log messages from applications
     *
     * @param tag     is the tag for message
     * @param message is the message to be logged
     */
    fun d(tag: String?, message: String?) {
        d(tag, message, Priority.LOW)
    }

    @SuppressLint("SwitchIntDef")
    fun d(tag: String?, message: String?, @PriorityConstants priority: Int) {
        when (priority) {
            Priority.VERY_HIGH, Priority.HIGH -> if (message != null && message.trim()
                    .isNotEmpty() && shouldLogOnFabric
            ) {
                FirebaseCrashlytics.getInstance().log(message)
            }
        }
        if (!shouldLogOnFabric) Log.d(tag, message!!)
    }

    /**
     * Method to log messages from applications
     *
     * @param tag       is the tag for message
     * @param throwable is the message to be logged
     * @param priority  is the priority of message to be logged
     */
    fun wtf(tag: String?, throwable: Throwable, @PriorityConstants priority: Int) {
        when (priority) {
            Priority.VERY_HIGH, Priority.HIGH -> if (throwable.message != null) {
                if (!shouldLogOnFabric) Log.e(tag, throwable.message, throwable) else {
                    FirebaseCrashlytics.getInstance().recordException(throwable)
                }
            }
            Priority.MEDIUM, Priority.LOW, Priority.VERY_LOW -> if (!shouldLogOnFabric) Log.e(
                tag,
                throwable.message,
                throwable
            )
            else -> if (!shouldLogOnFabric) Log.e(tag, throwable.message, throwable)
        }
    }

    /**
     * Method to log messages from applications
     *
     * @param tag      is the tag for message
     * @param message  is the message to be logged
     * @param priority is the priority of the logging defined by [class][com.grofers.customerapp.utils.CommonLib.Priority]
     */
    fun m(tag: String?, message: String?, @PriorityConstants priority: Int) {
        when (priority) {
            Priority.VERY_HIGH, Priority.HIGH -> if (message != null && message.trim()
                    .isNotEmpty()
            ) {
                if (!shouldLogOnFabric) Log.d(tag, message) else {
                    FirebaseCrashlytics.getInstance().log(message)
                }
            }
            Priority.MEDIUM, Priority.LOW, Priority.VERY_LOW -> if (!shouldLogOnFabric) Log.d(
                tag,
                message!!
            )
            else -> if (!shouldLogOnFabric) Log.d(tag, message!!)
        }
    }

    /**
     * Method to log Errors from application
     *
     * @param tag      is the tag for message
     * @param error    is the error message to be logged
     * @param priority is the priority of the logging defined by [class][com.grofers.customerapp.utils.CommonLib.Priority]
     * @param dict     is the extra params to be passed with exception
     */
    fun e(
        tag: String?,
        error: String?,
        @PriorityConstants priority: Int,
        dict: Map<String?, String?>
    ) {
        when (priority) {
            Priority.VERY_HIGH, Priority.HIGH -> if (error != null && error.trim().isNotEmpty()) {
                if (!shouldLogOnFabric) {
                    Log.e(tag, "$error\nDATA :\n$dict")
                } else {
                    FirebaseCrashlytics.getInstance().log(error)
                }
            }
            Priority.MEDIUM, Priority.LOW, Priority.VERY_LOW -> if (!shouldLogOnFabric) {
                Log.e(tag, "$error\nDATA :\n$dict")
            }
            else -> if (!shouldLogOnFabric) {
                Log.e(tag, "$error\nDATA :\n$dict")
            }
        }
    }
}