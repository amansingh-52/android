package com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations

import androidx.annotation.IntDef

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
@IntDef(
	NoContentViewType.DEFAULT,
	NoContentViewType.TYPE_NO_INTERNET,
	NoContentViewType.TYPE_SOMETHING_WRONG,
	NoContentViewType.TYPE_EMPTY_CONTENT,
	NoContentViewType.TYPE_NO_LOCATION,
	NoContentViewType.TYPE_NON_SERVICEABLE,
	NoContentViewType.TYPE_CUSTOM,
	NoContentViewType.TYPE_EMPTY_ADDRESS,
	NoContentViewType.TYPE_EMPTY_FILTER,
	NoContentViewType.TYPE_EMPTY_WALLET,
	NoContentViewType.TYPE_NO_IMPORT_ADDRESS
)
@Retention(AnnotationRetention.SOURCE)
annotation class NoContentViewType {

	companion object {

		const val DEFAULT = -1
		const val TYPE_CUSTOM = 0
		const val TYPE_NO_INTERNET = 1
		const val TYPE_SOMETHING_WRONG = 2
		const val TYPE_EMPTY_CONTENT = 3
		const val TYPE_NO_LOCATION = 4
		const val TYPE_NON_SERVICEABLE = 5
		const val TYPE_EMPTY_ADDRESS = 6
		const val TYPE_EMPTY_WALLET = 7
		const val TYPE_EMPTY_FILTER = 8
		const val TYPE_NO_IMPORT_ADDRESS = 9
	}
}

fun @receiver:NoContentViewType Int.name() = when (this) {
	NoContentViewType.DEFAULT -> "DEFAULT"
	NoContentViewType.TYPE_CUSTOM -> "TYPE_CUSTOM"
	NoContentViewType.TYPE_NO_INTERNET -> "TYPE_NO_INTERNET"
	NoContentViewType.TYPE_SOMETHING_WRONG -> "TYPE_SOMETHING_WRONG"
	NoContentViewType.TYPE_EMPTY_CONTENT -> "TYPE_EMPTY_CONTENT"
	NoContentViewType.TYPE_NO_LOCATION -> "TYPE_NO_LOCATION"
	NoContentViewType.TYPE_NON_SERVICEABLE -> "TYPE_NON_SERVICEABLE"
	NoContentViewType.TYPE_EMPTY_ADDRESS -> "TYPE_EMPTY_ADDRESS"
	NoContentViewType.TYPE_EMPTY_WALLET -> "TYPE_EMPTY_WALLET"
	NoContentViewType.TYPE_EMPTY_FILTER -> "TYPE_EMPTY_FILTER"
	NoContentViewType.TYPE_NO_IMPORT_ADDRESS -> "TYPE_NO_IMPORT_ADDRESS"
	else -> "TYPE_UNKNOWN"
}
