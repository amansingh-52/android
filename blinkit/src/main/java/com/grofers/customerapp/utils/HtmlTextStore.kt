package com.grofers.customerapp.utils

import android.text.Html
import android.text.Spanned

object HtmlTextStore {
    private var htmlTextMap: MutableMap<String, Spanned> = SizeLimitMap(50)

    fun getHtmlText(text: String): Spanned? {
        val spanned: Spanned?
        if (htmlTextMap.containsKey(text)) {
            spanned = htmlTextMap[text]
        } else {
            spanned = Html.fromHtml(text)
            htmlTextMap[text] = spanned
        }
        return spanned
    }
}