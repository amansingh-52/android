package com.grofers.customerapp.ui.screens.login.utils

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.SystemClock
import androidx.core.content.ContentResolverCompat
import androidx.core.os.CancellationSignal
import com.blinkit.blinkitCommonsKit.utils.extensions.ternary
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import java.io.Closeable
import java.lang.ref.WeakReference

private const val CAN_LOGIN_WITH_ZOMATO_CACHE_TIMEOUT = 6000

const val ZOMATO_LOGIN_TAG = "ZOMATO_LOGIN"

class ZLoginUtil(isLoginWithZEnabledFromRemoteConfig: Boolean): Closeable {

	private var isLoginWithZEnabled: Boolean
	private var scope: CoroutineScope? = null

	init {
		this.isLoginWithZEnabled =
			BuildConfig.DEBUG.not() && isLoginWithZEnabledFromRemoteConfig && (UserDetailsHelper.loginConfigModel?.isLoginWithZEnabled
				?: UserDetailsHelper.isInternationalUserFlowEnabled().not())
	}

	/**
	 * Used for acquiring lock
	 * @see [mutex][mutex]
	 */
	private var isQueryRunning = false
	private val mutex = Mutex(isQueryRunning)
	private var queryLastExecutedAt: Long = 0

	/**
	 * holds cached value of can login with zomato query
	 *
	 * @see [canLoginWithZomato][canLoginWithZomato]
	 */
	private var canLoginWithZomatoCached: Boolean = false
	private var cursor: WeakReference<Cursor>? = null
	private var cancellationSignal = CancellationSignal().apply {
		setOnCancelListener {
			Timber.d("cursor : cancellation signal RECEIVED")
		}
	}

	override fun close() {
		cancellationSignal.cancel()
		cursor?.get()?.close()
		cursor?.clear()
		scope?.cancel()
	}

	suspend fun canFetchZToken(context: Context?, onTrue: () -> Unit, onFalse: () -> Unit) = coroutineScope {
		if (context == null) {
			onFalse()
			return@coroutineScope
		}

		try {
			val canLogin =
				LoginSignUpUtils.zLoginEnabled || (isLoginWithZEnabled && canLoginWithZomato(context, onFalse))
			canLogin.ternary(onTrue, onFalse)
		} catch (t: Throwable) {
			Timber.e(Throwable("${ZOMATO_LOGIN_TAG}: ${t.message}", t))
			Timber.tag(ZOMATO_LOGIN_TAG).e(t)
			onFalse()
		}
	}

	private suspend fun canLoginWithZomato(context: Context, onError: () -> Unit): Boolean = mutex.withLock {
		isQueryRunning = true

		if (isCacheValid()) {
			isQueryRunning = false
			return canLoginWithZomatoCached
		}

		val intent = Intent(Constants.ZOMATO_LOGIN_CONSENT_SCREEN)
		context.packageManager?.let { packageManager -> intent.resolveActivity(packageManager) } ?: run {
			isQueryRunning = false
			return false
		}

		/**
		 * Creating a new scope was necessary. Because query pauses the code
		 * execution hence whole login process is delayed unnecessarily.
		 * So we are executing query in a separate scope.
		 */
		scope?.cancel()

		scope = CoroutineScope(Dispatchers.IO + CoroutineExceptionHandler { _, throwable ->
			Timber.e(throwable)
			onError()
		})

		//start a query job
		val queryJob = scope?.launch {
			try {
				val resolver = context.contentResolver ?: run {
					canLoginWithZomatoCached = false
					isQueryRunning = true
					return@launch
				}

				val cursor = ContentResolverCompat.query(
					resolver,
					Uri.parse(Constants.ZOMATO_CONTENT_PROVIDER_LOGIN_BUTTON),
					arrayOf(Constants.ZOMATO_SHOW_LOGIN_BUTTON),
					null,
					null,
					null,
					cancellationSignal
				)
				this@ZLoginUtil.cursor = WeakReference(cursor)
			} catch (e: Exception) {
				Timber.d("cursor :  exception $e")
				canLoginWithZomatoCached = false
			}

		}

		withTimeoutOrNull(2000) {
			queryJob?.join()
		} ?: run {
			canLoginWithZomatoCached = false
		}

		queryJob?.cancel()
		scope?.cancel()

		queryLastExecutedAt = SystemClock.elapsedRealtime()

		// A MatrixCursor is returned by ZomatoDataContentProvider
		val resultMatrix = cursor?.get() ?: run {
			isQueryRunning = false
			return false
		}

		canLoginWithZomatoCached = if (resultMatrix.moveToFirst()) {
			resultMatrix.getString(0).toBooleanStrictOrNull() ?: false
		} else false

		isQueryRunning = false
		canLoginWithZomatoCached

	}

	private fun isCacheValid() =
		(SystemClock.elapsedRealtime() - queryLastExecutedAt) <= CAN_LOGIN_WITH_ZOMATO_CACHE_TIMEOUT
}
