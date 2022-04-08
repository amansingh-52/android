package com.grofers.customerapp.utils

import android.text.Html
import android.text.Spanned

object HtmlTextStore {

    var htmlTextMap: MutableMap<String, Spanned> = SizeLimitMap(50)

    fun getHtmlText(text: String): Spanned? {
        val spanned: Spanned?
        if (htmlTextMap.containsKey(text)) {
            spanned = htmlTextMap[text]
        } else {
            spanned = Html.fromHtml(text)
            HtmlTextStore.setHtmlText(text, spanned)
        }
        return spanned
    }

    private fun setHtmlText(text: String, htmlText: Spanned) {
        htmlTextMap[text] = htmlText
    }

}