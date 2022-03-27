package com.grofers.customerapp.utils;


//import android.content.Context;
//import android.net.Uri;
//import android.text.Html;
//import android.text.SpannableString;
//import android.text.SpannableStringBuilder;
//import android.text.Spanned;
//import android.text.SpannedString;
//import android.text.TextUtils;
//import android.text.style.ForegroundColorSpan;
//
//import androidx.annotation.StringRes;
//
//import com.grofers.customerapp.R;
//import com.grofers.customerapp.activities.AsyncTask;
//import com.grofers.customerapp.application.GrofersApplication;
//import com.grofers.customerapp.interfaces.WebUrlTypeCallback;
//import com.grofers.customerapp.log.Log;
//import com.grofers.customerapp.webview.GrofersWebView;
//
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.io.UnsupportedEncodingException;
//import java.lang.ref.WeakReference;
//import java.net.URLDecoder;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Iterator;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//
//import static org.apache.http.protocol.HTTP.UTF_8;

//public class StringUtils {
//
//    private static final String LOG_TAG = StringUtils.class.getSimpleName();
//
//    public static final int STRING_INDEX_NOT_FOUND = -1;
//
//    public static String getString(Context context, @StringRes int resId) {
//        return context.getString(resId);
//    }
//
//    public static String getString(Context context, @StringRes int resId, Object... formatArgs) {
//        return context.getString(resId, formatArgs);
//    }
//
//    public static String replaceSpecialCharactersWithUnderscore(String input) {
//        input = input.replaceAll("[^a-zA-Z0-9]+", "_");
//        return input;
//    }
//
//    public static List<String> getListFromString(String inputString) {
//        List<String> stringList = new ArrayList<>();
//        if (!TextUtils.isEmpty(inputString)) {
//            stringList = Arrays.asList(inputString.split(" "));
//        }
//        return stringList;
//    }
//
//    public static List<String> getListFromString(String inputString, String delimiter) {
//        List<String> stringList = new ArrayList<>();
//        if (!TextUtils.isEmpty(inputString) && !TextUtils.isEmpty(delimiter)) {
//            if (inputString != null)
//                stringList = Arrays.asList(inputString.split(delimiter));
//        }
//        return stringList;
//    }
//
//    public static String[] getArrayFromString(String inputString, String delimiter) {
//        if (!TextUtils.isEmpty(inputString) && !TextUtils.isEmpty(delimiter)) {
//            if (inputString != null)
//                return inputString.split(delimiter);
//        }
//        return null;
//    }
//
//    public static String getCommaSeparatedStringFromList(List<String> strings) {
//        return combineStringListBySeparator(strings, ", ");
//    }
//
//    public static String combineStringListBySeparator(List<String> strings, String separator) {
//
//        if (!ListUtils.isValidList(strings)) {
//            return null;
//        }
//        if (strings.size() == 1) {
//            return strings.get(0);
//        }
//
//        StringBuilder stringBuilder = new StringBuilder(strings.get(0));
//
//        for (int index = 1; index < strings.size(); index++) {
//            stringBuilder.append(separator).append(strings.get(index));
//        }
//
//        return stringBuilder.toString();
//    }
//
//    // THIS IS PROCESS INTENSIVE PARSING, BEST RUN IT ON A DIFFERENT THREAD OR ASYNC TASK
//    public static String parseResponseJSONForKey(String responseKey, JSONObject jsonObject) {
//        if (jsonObject != null) {
//            try {
//                if (jsonObject.has(responseKey)) {
//                    return String.valueOf(jsonObject.get(responseKey));
//                }
//
//                Iterator<String> keyIterator = jsonObject.keys();
//                while (keyIterator.hasNext()) {
//                    String nextKey = keyIterator.next();
//                    Object nextJsonObject = jsonObject.get(nextKey);
//                    if (nextJsonObject != null) {
//                        if (nextJsonObject instanceof JSONObject) {
//                            String parsedValueString = parseResponseJSONForKey(responseKey, (JSONObject) nextJsonObject);
//                            if (!TextUtils.isEmpty(parsedValueString)) {
//                                return parsedValueString;
//                            }
//                        } else if (nextJsonObject instanceof JSONArray) {
//                            JSONArray jsonArray = (JSONArray) nextJsonObject;
//                            for (int counter = 0; counter < jsonArray.length(); counter++) {
//                                JSONObject jsonObjectInArray = jsonArray.getJSONObject(counter);
//                                String parsedValueString = parseResponseJSONForKey(responseKey, jsonObjectInArray);
//                                if (!TextUtils.isEmpty(parsedValueString)) {
//                                    return parsedValueString;
//                                }
//                            }
//                        }
//                    }
//                }
//            } catch (JSONException e) {
//                e.printStackTrace();
//            }
//        }
//        return null;
//    }
//
//    public static String addHashPrefix(String querySource) {
//        return "#".concat(querySource);
//    }
//
//    public static SpannableStringBuilder getMediumFontString(String string) {
//        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(string);
//        spannableStringBuilder.setSpan(new CustomTypefaceSpan(GrofersApplication.getTypeFaceMedium()), 0, spannableStringBuilder.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
//        return spannableStringBuilder;
//    }
//
//    public static String formatSetAsCsv(Set<String> stringSet) {
//        if (ListUtils.isValidSet(stringSet)) {
//            List<String> stringList = ListUtils.convertSetToList(stringSet);
//            return formatListAsCsv(stringList);
//        } else {
//            return "";
//        }
//    }
//
//    public static String formatListAsCsv(List<String> stringList) {
//        String finalString = "";
//        if (ListUtils.isValidList(stringList)) {
//            int stringListSize = stringList.size();
//            for (int stringPos = 0; stringPos < stringListSize; stringPos++) {
//                finalString += stringList.get(stringPos);
//                if (stringPos < stringListSize - 1)
//                    finalString += ", ";
//            }
//        }
//        return finalString;
//    }
//
//    public static String getValidatedText(String htmlText) {
//        return TextUtils.isEmpty(htmlText) ? "" : htmlText;
//    }
//
//    public static String format(String inputText, int intValue) {
//        return !TextUtils.isEmpty(inputText) ? String.format(inputText, intValue) : "";
//    }
//
//    public static String getPipeEnclosedString(String ids) {
//        StringBuilder builder = new StringBuilder();
//        builder.append(CommonLib.DELIMITER)
//                .append(ids)
//                .append(CommonLib.DELIMITER);
//        return builder.toString();
//    }
//
//    public static String format(String inputText, float floatValue) {
//        return !TextUtils.isEmpty(inputText) ? String.format(inputText, floatValue) : "";
//    }
//
//    public static String format(String inputText, String... formatArgs) {
//        return !TextUtils.isEmpty(inputText) ? String.format(inputText, formatArgs) : "";
//    }
//
//    public static String getPluralString(int stringId, Context context, int num) {
//        return context.getResources().getQuantityString(stringId, num, num);
//    }
//
//    public static void getWebUrlType(final String webUrl, RemoteConfigUtils remoteConfigUtils, WebUrlTypeCallback webUrlTypeCallback) {
//
//        final WeakReference<WebUrlTypeCallback> callbackWeakReference = new WeakReference<>(webUrlTypeCallback);
//        final String internalDomainsJsonString = remoteConfigUtils.getWebInternalDomains();
//        final String whitelistedDomainsJsonString = remoteConfigUtils.getWebWhitelistedDomains();
//        new AsyncTask<Void, Void, GrofersWebView.UrlType>() {
//            @Override
//            protected GrofersWebView.UrlType doInBackground(Void... voids) {
//                if (!TextUtils.isEmpty(webUrl)) {
//                    final Uri webUri = Uri.parse(getDecodedUrl(webUrl));
//                    if (webUri != null && !TextUtils.isEmpty(webUri.toString())) {
//                        if (isUriInJsonArray(webUri, getDecodedUrl(internalDomainsJsonString)))
//                            return GrofersWebView.UrlType.INTERNAL;
//                        if (isUriInJsonArray(webUri, getDecodedUrl(whitelistedDomainsJsonString)))
//                            return GrofersWebView.UrlType.WHITELISTED;
//                    }
//                }
//                return GrofersWebView.UrlType.UNLISTED;
//            }
//
//            @Override
//            protected void onPostExecute(GrofersWebView.UrlType urlType) {
//                super.onPostExecute(urlType);
//                if (CommonLib.isReferenceLive(callbackWeakReference)) {
//                    callbackWeakReference.get().onResolveUrl(urlType);
//                }
//            }
//        }.execute();
//    }
//
//    private static boolean isUriInJsonArray(Uri webUri, String jsonArrayString) {
//
//        if (webUri != null && !TextUtils.isEmpty(jsonArrayString)) {
//            try {
//                JSONArray jsonArray = new JSONArray(jsonArrayString);
//                for (int index = 0; index < jsonArray.length(); index++) {
//                    Uri uri = Uri.parse(jsonArray.getString(index));
//                    if (uri != null
//                            && uri.getScheme() != null
//                            && uri.getHost() != null
//                            && uri.getScheme().equalsIgnoreCase(webUri.getScheme())
//                            && uri.getHost().equalsIgnoreCase(webUri.getHost()))
//                        return true;
//                }
//            } catch (JSONException e) {
//                Log.e(LOG_TAG, e, CommonLib.Priority.HIGH);
//            }
//        }
//
//        return false;
//    }
//
//    private static String getDecodedUrl(String url) {
//        try {
//            return URLDecoder.decode(url, UTF_8);
//        } catch (UnsupportedEncodingException e) {
//            Log.e(LOG_TAG, e.getMessage(), CommonLib.Priority.HIGH);
//            return "";
//        }
//    }
//
//    public static Spanned getFormattedText(String htmlText) {
//        if (TextUtils.isEmpty(htmlText)) {
//            return new SpannedString("");
//        } else {
//            return Html.fromHtml(htmlText);
//        }
//    }
//
//    public static boolean isValidStringArray(String[] array) {
//        return array != null && array.length > 0;
//    }
//
//    public static boolean listHasSimilar(List<String> stringList, String identifierKey) {
//        return getIndexOfSimilar(stringList, identifierKey) >= 0;
//    }
//
//    public static int getIndexOfSimilar(List<String> stringList, String identifierKey) {
//        if (!ListUtils.isValidList(stringList) && TextUtils.isEmpty(identifierKey)) {
//            return -1;
//        }
//
//        int counter = 0;
//        for (String stringItem : stringList) {
//            if (!TextUtils.isEmpty(stringItem) && stringItem.contains(identifierKey)) {
//                return counter;
//            }
//            counter++;
//        }
//        return -1;
//    }
//
//    public static SpannableString getFreeInGreenText(Context context, String text) {
//
//        if (text == null)
//            return null;
//
//        SpannableString spannableMessage = new SpannableString(text);
//        int freeStart = text.toLowerCase().indexOf("FREE".toLowerCase());
//        int freeEnd = freeStart + "FREE".length();
//
//        if (freeStart >= 0) {
//            spannableMessage.setSpan(new ForegroundColorSpan(UIUtils.getColor(context, R.color.green_54b226)), freeStart, freeEnd, 0);
//        }
//
//        return spannableMessage;
//    }
//}
