package com.grofers.customerapp.common;

//import android.app.Application;
//import android.content.ContentProviderOperation;
//import android.content.ContentProviderResult;
//import android.content.ContentResolver;
//import android.content.ContentValues;
//import android.content.Context;
//import android.database.Cursor;
//import android.net.Uri;
//import android.text.TextUtils;
//import android.util.Pair;
//
//import com.google.gson.Gson;
//import com.grofers.customerapp.R;
//import com.grofers.customerapp.application.GrofersApplication;
//import com.grofers.customerapp.data.DBWrapper;
//import com.grofers.customerapp.data.GrofersQueryHandler;
//import com.grofers.customerapp.data.StoreContract;
//import com.grofers.customerapp.data.StoreProviderUtils;
//import com.grofers.customerapp.executor.ThreadExecutor;
//import com.grofers.customerapp.fcm.NotificationUtil;
//import com.grofers.customerapp.interfaces.LocationRetrieveCallback;
//import com.grofers.customerapp.interfaces.ReadCartCallback;
//import com.grofers.customerapp.interfaces.RemoveItemCallback;
//import com.grofers.customerapp.interfaces.UpdateCartCallback;
//import com.grofers.customerapp.log.Log;
//import com.grofers.customerapp.models.CartJSON.Cart;
//import com.grofers.customerapp.models.CartJSON.CartMerchant;
//import com.grofers.customerapp.models.CartJSON.Items;
//import com.grofers.customerapp.models.CartJSON.Pricing;
//import com.grofers.customerapp.models.GeoCodeJSON.GooglePlacesLocationObject;
//import com.grofers.customerapp.models.address.Address;
//import com.grofers.customerapp.models.cart.CartItem;
//import com.grofers.customerapp.models.eventAttributes.CartAttributes;
//import com.grofers.customerapp.models.interstitial.DialogPopUp;
//import com.grofers.customerapp.models.interstitial.Promotion;
//import com.grofers.customerapp.models.merchantlist.Merchant;
//import com.grofers.customerapp.models.notification.DiscountCoupon;
//import com.grofers.customerapp.models.notification.Offer;
//import com.grofers.customerapp.models.product.Product;
//import com.grofers.customerapp.productlisting.ProductUtils;
//import com.grofers.customerapp.utils.AddressUtils;
//import com.grofers.customerapp.utils.CartUtils;
//import com.grofers.customerapp.utils.CommonLib;
//import com.grofers.customerapp.utils.ListUtils;
//import com.grofers.customerapp.utils.RemoteConfigUtils;
//
//import org.jetbrains.annotations.NotNull;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//
//import javax.inject.Inject;
//
//import io.reactivex.Completable;
//import io.reactivex.schedulers.Schedulers;

/**
 * Created by Skthinks on 09/06/17.
 * <p>
 * For all cart products related update/delete operations, remember to invalidate the cart cache or mark particular product as outdated
 * <p>
 * For all cart products related update/delete operations, remember to invalidate the cart cache or mark particular product as outdated
 * <p>
 * For all cart products related update/delete operations, remember to invalidate the cart cache or mark particular product as outdated
 * <p>
 * For all cart products related update/delete operations, remember to invalidate the cart cache or mark particular product as outdated
 */

/**
 * For all cart products related update/delete operations, remember to invalidate the cart cache or mark particular product as outdated
 */

//public class GrofersDatabaseManager {
//
//    public final String LOG_TAG = this.getClass().getSimpleName();
//
//    private Context mContext;
//
//    private GrofersQueryHandler grofersQueryHandler;
//
//    private ContentResolver contentResolver;
//
//    @Inject
//    protected ThreadExecutor threadExecutor;
//
//    @Inject
//    protected CartCache cartCache;
//
//    private final String SORT_BY_ADDITION_TIMESTAMP_DESC = StoreContract.CartEntry.ADDITION_TIMESTAMP + " DESC";
//
//    public GrofersDatabaseManager(Application application, GrofersQueryHandler grofersQueryHandler) {
//        mContext = application;
//        this.grofersQueryHandler = grofersQueryHandler;
//        this.contentResolver = mContext.getContentResolver();
//        GrofersApplication.getApplicationComponent().inject(this);
//    }
//
//    public void closeCursor(Cursor cursor) {
//        if (cursor != null) {
//            cursor.close();
//        }
//    }
//
//    /********************************************
//     * DIALOG_POP_ENTRY TABLE OPERATIONS
//     * ********************************************/
//
//    /**
//     * @param city
//     * @param dialogPopUp Syncs the current dialogPopups with the new ones in the API Call
//     *                    The PopUps within the existing DB which also are in the API response are retained
//     *                    Rest are deleted
//     */
//    public void cleanUpDialogPopups(String city, DialogPopUp dialogPopUp) {
//        try {
//            String[] projection = {StoreContract.DialogPopupEntry._ID, StoreContract.DialogPopupEntry.REPEAT_COUNT, StoreContract.DialogPopupEntry.LOCALITY};
//            Cursor cursor = contentResolver.query(StoreContract.DialogPopupEntry.CONTENT_URI, projection, null, null, null);
//            List<Integer> expiredPopups = new ArrayList<>();
//            while (cursor != null && cursor.moveToNext()) {
//                int id = cursor.getInt(cursor.getColumnIndex(StoreContract.DialogPopupEntry._ID));
//                String locality = cursor.getString(cursor.getColumnIndex(StoreContract.DialogPopupEntry.LOCALITY));
//                if ((locality != null && city != null && !locality.equals(city)) || locality == null)
//                    continue;
//                boolean expired = true;
//                Map<String, Promotion> promotionMap = dialogPopUp.getPromotions();
//                for (Map.Entry<String, Promotion> entry : promotionMap.entrySet()) {
//                    Promotion promotion = entry.getValue();
//                    if (promotion.getId() == id) {
//                        expired = false;
//                        break;
//                    }
//                }
//                if (expired)
//                    expiredPopups.add(id);
//            }
//            String where = StoreContract.DialogPopupEntry._ID + " = ?";
//            for (int i = 0; i < expiredPopups.size(); i++) {
//                String[] selectionArgs = new String[]{String.valueOf(expiredPopups.get(i))};
//                contentResolver.delete(StoreContract.DialogPopupEntry.CONTENT_URI, where, selectionArgs);
//            }
//            if (cursor != null) cursor.close();
//        } catch (Exception e) {
//            Log.e(LOG_TAG, e, CommonLib.Priority.MEDIUM);
//        }
//    }
//
//    /**
//     * @param city
//     * @param dialogPopUp Syncs the current dialogPopups with the new ones in the API Call
//     *                    The PopUps within the existing DB which also are in the API response are updated
//     *                    The remaining PopUps from within the DB are inserted into the DB
//     */
//    public String updateOrInsertDialogPopups(DialogPopUp dialogPopUp, boolean foundPopupToShow, String city) {
//        String popupId = null;
//        Map<String, Promotion> promotionMap = dialogPopUp.getPromotions();
//        List<String> ids = dialogPopUp.getCampaignIds();
//        if (ids == null)
//            return popupId;
//        for (int i = 0; i < ids.size(); i++) {
//            if (foundPopupToShow) break;
//            Promotion promotion = promotionMap.get(ids.get(i));
//            if (promotion == null) continue;
//            int promotionId = promotion.getId();
//            String selection = StoreContract.DialogPopupEntry._ID + " = ?";
//            String[] selectionArgs = {Integer.toString(promotionId)};
//            Cursor cursor = contentResolver.query(StoreContract.DialogPopupEntry.CONTENT_URI, null, selection, selectionArgs, null);
//            if (cursor != null && cursor.getCount() == 0) {
//                if (!DatabaseManagerUtils.isInsideTimeSlot(promotion.getPopUpSlot().getStartTime(), promotion.getPopUpSlot().getEndTime(), dialogPopUp.getPopUpConfig().getServerTime())) {
//                    closeCursor(cursor);
//                    continue;
//                }
//                ContentValues value = new ContentValues();
//                value.put(StoreContract.DialogPopupEntry._ID, promotionId);
//
//                value.put(StoreContract.DialogPopupEntry.REPEAT_INTERVAL, promotion.getRepeatConfig().getRepeatInterval());
//                value.put(StoreContract.DialogPopupEntry.LOCALITY, city);
//                if (foundPopupToShow) {
//                    value.put(StoreContract.DialogPopupEntry.REPEAT_COUNT, 1);
//                } else {
//
//
//                    value.put(StoreContract.DialogPopupEntry.LAST_SHOWN_TIME, String.valueOf(System.currentTimeMillis()));
//                    value.put(StoreContract.DialogPopupEntry.REPEAT_COUNT, 1);
//                    foundPopupToShow = true;
//                    popupId = ids.get(i);
//                }
//                Uri uri = contentResolver.insert(StoreContract.DialogPopupEntry.CONTENT_URI, value);
//                if (uri != null) {
//                    contentResolver.notifyChange(StoreContract.DialogPopupEntry.CONTENT_URI, null);
//                }
//            } else {
//                if (!foundPopupToShow && cursor != null) {
//                    cursor.moveToFirst();
//                    int repeatCount = cursor.getInt(cursor.getColumnIndex(StoreContract.DialogPopupEntry.REPEAT_COUNT));
//                    String repeatInterval = cursor.getString(cursor.getColumnIndex(StoreContract.DialogPopupEntry.REPEAT_INTERVAL));
//                    String lastTime = cursor.getString(cursor.getColumnIndex(StoreContract.DialogPopupEntry.LAST_SHOWN_TIME));
//                    if (DatabaseManagerUtils.isValidPopUpToShow(lastTime, repeatCount, promotion.getRepeatConfig().getRepeatCount(), repeatInterval, dialogPopUp.getPopUpConfig(), promotion)) {
//                        foundPopupToShow = true;
//                        popupId = ids.get(i);
//                        ContentValues value = new ContentValues();
//                        value.put(StoreContract.DialogPopupEntry.REPEAT_COUNT, repeatCount + 1);
//                        DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.LAST_TIME_POPUP_SHOWN, System.currentTimeMillis()).close();
//                        value.put(StoreContract.DialogPopupEntry.LAST_SHOWN_TIME, System.currentTimeMillis());
//                        String where = StoreContract.DialogPopupEntry._ID + "=?";
//                        selectionArgs = new String[]{String.valueOf(promotionId)};
//                        contentResolver.update(StoreContract.DialogPopupEntry.CONTENT_URI, value, where, selectionArgs);
//                    }
//                }
//            }
//            closeCursor(cursor);
//        }
//        return popupId;
//    }
//
//
//    /********************************************
//     * CART_ENTRY TABLE OPERATIONS
//     * ********************************************/
//
//    /**
//     * @param removeItemCallback Get sold out products first
//     *                           Then pass those entries in a cursor and remove them from the table
//     */
//    public void removeSoldOutProductsFromCart(@NotNull List<Product> oosProducts, @NotNull final RemoveItemCallback removeItemCallback) {
//        try {
//            ArrayList<ContentProviderOperation> ops = new ArrayList<>(oosProducts.size());
//
//            for (Product oosProduct : oosProducts) {
//                ContentProviderOperation operation;
//                if (oosProduct.getQuantity() <= 0) {
//                    operation = ContentProviderOperation.newDelete(StoreContract.CartEntry.CONTENT_URI)
//                            .withSelection(StoreContract.CartEntry.PRODUCT_ID + " = ? ", new String[]{String.valueOf(oosProduct.getProductID())})
//                            .build();
//                } else {
//                    operation = ContentProviderOperation.newUpdate(StoreContract.CartEntry.CONTENT_URI)
//                            .withSelection(StoreContract.CartEntry.PRODUCT_ID + " = ? ", new String[]{String.valueOf(oosProduct.getProductID())})
//                            .withValue(StoreContract.CartEntry.QUANTITY, oosProduct.getQuantity())
//                            .build();
//                }
//                ops.add(operation);
//            }
//            ContentProviderResult[] result = contentResolver.applyBatch(StoreContract.CONTENT_AUTHORITY, ops);
//            if (result.length <= 0) {
//                Log.e(LOG_TAG, "batch update failed", CommonLib.Priority.VERY_HIGH);
//            } else {
//                cartCache.invalidateCache();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            removeItemCallback.onDeleted();
//        }
//    }
//
//    public void syncCartWithBackendCart(List<CartItem> cartItems, final UpdateCartCallback updateItemCallback) {
//        if (cartItems == null) {
//            return;
//        }
//        Completable.create(emitter -> {
//            try {
//                ArrayList<ContentProviderOperation> ops = new ArrayList<>(cartItems.size());
//
//                for (CartItem cartItem : cartItems) {
//                    ContentProviderOperation operation;
//                    operation = ContentProviderOperation.newUpdate(StoreContract.CartEntry.CONTENT_URI)
//                            .withSelection(StoreContract.CartEntry.PRODUCT_ID + " = ? ", new String[]{String.valueOf(cartItem.getPid())})
//                            .withValue(StoreContract.CartEntry.PRICE, cartItem.getPrice())
//                            .withValue(StoreContract.CartEntry.SBC_PRICE, cartItem.getSbcPrice())
//                            .withValue(StoreContract.CartEntry.MRP, cartItem.getMrp())
//                            .build();
//                    ops.add(operation);
//                }
//                ContentProviderResult[] result = contentResolver.applyBatch(StoreContract.CONTENT_AUTHORITY, ops);
//                if (result.length <= 0) {
//                    Log.e(LOG_TAG, "batch update failed", CommonLib.Priority.VERY_HIGH);
//                } else {
//                    cartCache.invalidateCache();
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            } finally {
//                if (updateItemCallback != null) {
//                    updateItemCallback.onUpdated();
//                }
//            }
//            emitter.onComplete();
//        }).subscribeOn(Schedulers.from(threadExecutor)).subscribe();
//    }
//
//    /**
//     * Retrieve all Products in Cart and pass back the cursor
//     */
//    public void retrieveAllProductsInCartInOrder(int token, final GrofersQueryHandler.QueryListener listener) {
//        retrieveProductsInCartAsync(token, listener, null, SORT_BY_ADDITION_TIMESTAMP_DESC);
//    }
//
//    /**
//     * @param token
//     * @param listener
//     * @param projection Generic to retrieve products Async
//     */
//    public void retrieveProductsInCartAsync(int token, final GrofersQueryHandler.QueryListener listener, String[] projection, String sortOrder) {
//        grofersQueryHandler.startQuery(token, StoreContract.CartEntry.CONTENT_URI, projection, null, null, sortOrder, new GrofersQueryHandler.QueryListener() {
//
//            @Override
//            public void onQueryComplete(int token, Object cookie, Cursor cursor) {
//                listener.onQueryComplete(token, cookie, cursor);
//            }
//        });
//    }
//
//    /**
//     * Retrives All Products currently in Cart
//     *
//     * @return
//     */
//    public Cursor retrieveAllProductsInCart() {
//        return retrieveProductsInCart(null, null, null);
//    }
//
//    /**
//     * Retrives All Products currently in Cart with Mrp, Qty and Price
//     *
//     * @return
//     */
//    public Cursor retrieveAllProductsInCartForAnalytics() {
//        String[] projection = new String[]{
//                StoreContract.CartEntry._ID,
//                StoreContract.CartEntry.PRODUCT_ID,
//                StoreContract.CartEntry.PRODUCT_NAME,
//                StoreContract.CartEntry.PRODUCT_TYPE,
//                StoreContract.CartEntry.QUANTITY,
//                StoreContract.CartEntry.MRP,
//                StoreContract.CartEntry.PRICE};
//        return retrieveProductsInCart(projection, null, null);
//    }
//
//    /**
//     * @param subtype
//     * @return All products in cart of given subtype
//     */
//    public Cursor retrieveProductsOfSubtype(String subtype) {
//        String selection = StoreContract.CartEntry.PRODUCT_SUBTYPE + " = ?";
//        String[] selectionArgs = new String[]{subtype};
//        String[] projection = new String[]{
//                StoreContract.CartEntry._ID,
//                StoreContract.CartEntry.PRODUCT_ID,
//                StoreContract.CartEntry.PRODUCT_NAME,
//                StoreContract.CartEntry.PRODUCT_TYPE,
//                StoreContract.CartEntry.QUANTITY,
//                StoreContract.CartEntry.MRP,
//                StoreContract.CartEntry.PRICE};
//        return retrieveProductsInCart(projection, selection, selectionArgs);
//    }
//
//    /**
//     * @param subtype
//     * @return All products in cart of given subtype
//     */
//    public void deleteProductsOfSubtype(String subtype, final RemoveItemCallback removeItemCallback) {
//        String selection = StoreContract.CartEntry.PRODUCT_SUBTYPE + " = ?";
//        String[] selectionArgs = new String[]{subtype};
//        grofersQueryHandler.startDelete(StoreContract.CartEntry.CONTENT_URI, selection, selectionArgs, new GrofersQueryHandler.AsyncDeleteListener() {
//
//            @Override
//            public void onDeleteComplete(int token, Object cookier, int result) {
//                //we don't know which exact products are deleted, invalidate the cache
//                cartCache.invalidateCache();
//                removeItemCallback.onDeleted();
//            }
//        });
//    }
//
//    /**
//     * @param typeId
//     * @return All products in cart of given subtype
//     */
//    public void deleteProductsOfTypeId(String typeId, final RemoveItemCallback removeItemCallback) {
//        String selection = StoreContract.CartEntry.TYPE_ID + " = ?";
//        String[] selectionArgs = new String[]{typeId};
//        grofersQueryHandler.startDelete(StoreContract.CartEntry.CONTENT_URI, selection, selectionArgs, new GrofersQueryHandler.AsyncDeleteListener() {
//
//            @Override
//            public void onDeleteComplete(int token, Object cookier, int result) {
//                //we don't know which exact products are deleted, invalidate the cache
//                cartCache.invalidateCache();
//                removeItemCallback.onDeleted();
//            }
//        });
//    }
//
//    /**
//     * @param productId
//     * @return Retrieves quantity and product message for given product
//     */
//    public Cursor retrieveMessageQtyOfProducts(long productId) {
//        String selection = StoreContract.CartEntry.PRODUCT_ID + " = ?";
//        String[] selectionArgs = new String[]{String.valueOf(productId)};
//        String[] projection = new String[]{
//                StoreContract.CartEntry.MESSAGE_INFO,
//                StoreContract.CartEntry.QUANTITY,
//                StoreContract.CartEntry.INVENTORY};
//        return retrieveProductsInCart(projection, selection, selectionArgs);
//    }
//
//    public Cursor retrieveMappingIdQtyInCart() {
//        String[] projection = new String[]{StoreContract.CartEntry._ID, StoreContract.CartEntry.QUANTITY};
//        return retrieveProductsInCart(projection, null, null, null);
//    }
//
//    public Cursor retrieveProductIdQtyAndInventoryInCart() {
//        String[] projection = new String[]{StoreContract.CartEntry.PRODUCT_ID, StoreContract.CartEntry.QUANTITY, StoreContract.CartEntry.INVENTORY};
//        return retrieveProductsInCart(projection, null, null, null);
//    }
//
//    public Cursor retrieveProductIdQtyInventoryInCart() {
//        String[] projection = new String[]{StoreContract.CartEntry.PRODUCT_ID, StoreContract.CartEntry.QUANTITY, StoreContract.CartEntry.INVENTORY};
//        return retrieveProductsInCart(projection, null, null, null);
//    }
//
//    /**
//     * Generic method to retrieve products from cart
//     */
//    public Cursor retrieveProductsInCart(String[] projection, String selection, String[] selectionArgs) {
//        return retrieveProductsInCart(projection, selection, selectionArgs, SORT_BY_ADDITION_TIMESTAMP_DESC);
//    }
//
//    /**
//     * Generic method to retrieve products from cart
//     */
//    public Cursor retrieveProductsInCart(String[] projection, String selection, String[] selectionArgs, String order) {
//        return contentResolver.query(StoreContract.CartEntry.CONTENT_URI, projection, selection, selectionArgs, order);
//    }
//
//    /**
//     * @param id
//     * @param listener Retrieve all products for given merchant
//     */
//    public void getItemsOfMerchant(long id, final GrofersQueryHandler.QueryListener listener) {
//        String selection = StoreContract.CartEntry.MERCHANT_ID + " = ?";
//        String[] selectionArgs = new String[]{String.valueOf(id)};
//        grofersQueryHandler.startQuery(StoreContract.CartEntry.CONTENT_URI, null, selection, selectionArgs, null, new GrofersQueryHandler.QueryListener() {
//            @Override
//            public void onQueryComplete(int token, Object cookie, Cursor cursor) {
//                listener.onQueryComplete(token, cookie, cursor);
//            }
//        });
//    }
//
//    /**
//     * @param productId
//     * @param removeItemCallback Removes specific item from the cart
//     */
//    public void deleteItemFromCartAsync(final String productId, final RemoveItemCallback removeItemCallback) {
//        String where = StoreContract.CartEntry.PRODUCT_ID + "=?";
//        String[] selectionArgs = new String[]{productId};
//        grofersQueryHandler.startDelete(StoreContract.CartEntry.CONTENT_URI, where, selectionArgs, new GrofersQueryHandler.AsyncDeleteListener() {
//
//            @Override
//            public void onDeleteComplete(int token, Object cookier, int result) {
//                cartCache.removeFromCache(Long.parseLong(productId));
//                removeItemCallback.onDeleted();
//            }
//        });
//    }
//
//    /**
//     * @param productId
//     * @param quantity            Update Product Quantity
//     * @param unavailableQuantity
//     */
//    public int updateProductQuantity(String productId, int quantity, int unavailableQuantity, boolean shouldUpdateTimestamp) {
//        ContentValues values = new ContentValues();
//        if (shouldUpdateTimestamp)
//            values.put(StoreContract.CartEntry.UPDATION_TIMESTAMP, System.currentTimeMillis());
//        values.put(StoreContract.CartEntry.QUANTITY, quantity);
//        if (unavailableQuantity >= 0) {
//            values.put(StoreContract.CartEntry.UNAVAILABLE_QUANTITY, unavailableQuantity);
//        }
//        return updateProductAttributes(productId, values);
//    }
//
//    /**
//     * @param productId
//     * @param values
//     * @return Generic Method to update Product Attributes
//     */
//    private int updateProductAttributes(String productId, ContentValues values) {
//        String where = StoreContract.CartEntry.PRODUCT_ID + "=?";
//        String[] selectionArgs = new String[]{productId};
//        cartCache.setOutdated(Long.parseLong(productId));
//        return contentResolver.update(StoreContract.CartEntry.CONTENT_URI, values, where, selectionArgs);
//    }
//
//    /**
//     * Empty the cart
//     */
//    public void clearCart() {
//        cartCache.invalidateCache();
//        contentResolver.delete(StoreContract.CartEntry.CONTENT_URI, null, null);
//    }
//
//    /**
//     * Get total items and quantity cursor for cart
//     *
//     * @return
//     */
//    public Cursor getCartQuantityPrice() {
//        String[] projection = new String[]{
//                "sum(" + StoreContract.CartEntry.QUANTITY + " * " + StoreContract.CartEntry.PRICE + ") as " + CartAttributes.TOTAL_PRICE,
//                "sum( CASE WHEN " + StoreContract.CartEntry.SBC_ENABLED + "=1 THEN "
//                        + StoreContract.CartEntry.QUANTITY + " * " + StoreContract.CartEntry.SBC_PRICE +
//                        " ELSE " + StoreContract.CartEntry.QUANTITY + " * " + StoreContract.CartEntry.PRICE + " END" +
//                        ") as " + CartAttributes.TOTAL_SBC_PRICE,
//                "sum(" + StoreContract.CartEntry.QUANTITY + " * " + StoreContract.CartEntry.MRP + ") as " + CartAttributes.TOTAL_MRP,
//                "sum(" + StoreContract.CartEntry.QUANTITY + " * " + StoreContract.CartEntry.WW_REWARD_POINTS + ") as " + CartAttributes.TOTAL_REWARD_POINTS,
//                "sum(" + StoreContract.CartEntry.QUANTITY + ") as " + CartAttributes.QUANTITY};
//        return contentResolver.query(StoreContract.CartEntry.CONTENT_URI, projection, null, null, null);
//    }
//
//    /**
//     * Get Unique Sku in cart
//     *
//     * @return
//     */
//    public int getUniqueSkUsInCart() {
//        int uniqueSkuInCart = 0;
//        Cursor cursor = contentResolver.query(StoreContract.CartEntry.CONTENT_URI, null, null, null, null);
//        if (cursor.moveToNext()) {
//            uniqueSkuInCart = cursor.getCount();
//        }
//        cursor.close();
//        return uniqueSkuInCart;
//    }
//
//    /**
//     * Get Unique merchants in cart
//     *
//     * @return
//     */
//    public Set<String> getUniqueMerchantsInCart() {
//        Set<String> merchantIds = new HashSet<>();
//        String[] projection = new String[]{
//                "DISTINCT " + StoreContract.CartEntry.MERCHANT_ID};
//        Cursor cursor = contentResolver.query(StoreContract.CartEntry.CONTENT_URI, projection, null, null, null);
//        if (cursor != null && cursor.getCount() > 0) {
//            while (cursor.moveToNext()) {
//                String mId = cursor.getString(cursor.getColumnIndex(StoreContract.CartEntry.MERCHANT_ID));
//                merchantIds.add(mId);
//            }
//        }
//        closeCursor(cursor);
//        return merchantIds;
//    }
//
//    /**
//     * Insert product into cart Database
//     *
//     * @param product
//     * @param merchant
//     * @param currentQuantity
//     * @return
//     */
//    public Uri insertCartProductToDB(Product product, Merchant merchant, int currentQuantity) {
//        ContentValues value = new ContentValues();
//        long timestamp = System.currentTimeMillis();
//        String messageInfoTitle = product.getMessageInfo() != null ? product.getMessageInfo().getTitle() : "";
//
//        value.put(StoreContract.CartEntry._ID, String.valueOf(product.getMappingId()));
//        value.put(StoreContract.CartEntry.QUANTITY, currentQuantity + 1);
//        value.put(StoreContract.CartEntry.MERCHANT_ID, merchant.getId());
//        value.put(StoreContract.CartEntry.PRODUCT_NAME, product.getName());
//        value.put(StoreContract.CartEntry.BRAND, product.getBrand());
//        value.put(StoreContract.CartEntry.PRICE, product.getPrice());
//        value.put(StoreContract.CartEntry.MERCHANT_NAME, merchant.getName());
//        value.put(StoreContract.CartEntry.INVENTORY, product.getInventory());
//        value.put(StoreContract.CartEntry.UNIT, product.getUnit());
//        value.put(StoreContract.CartEntry.MIN_ORDER, merchant.getMinOrder());
//        value.put(StoreContract.CartEntry.IMAGE_URL, product.getImageUrl());
//        value.put(StoreContract.CartEntry.MRP, String.valueOf(product.getMrp()));
//        value.put(StoreContract.CartEntry.PRODUCT_ID, product.getProductID());
//        StoreProviderUtils.insertPrimaryCategoryInfoForAnalytics(value, StoreContract.CartEntry.L0_CATEGORY, product.getL0Category());
//        StoreProviderUtils.insertPrimaryCategoryInfoForAnalytics(value, StoreContract.CartEntry.L1_CATEGORY, product.getL1Category());
//        StoreProviderUtils.insertPrimaryCategoryInfoForAnalytics(value, StoreContract.CartEntry.L2_CATEGORY, product.getLeafCategory());
//        value.put(StoreContract.CartEntry.PTYPE, product.getPType());
//        value.put(StoreContract.CartEntry.CHAIN_ID, merchant.getChainId());
//        value.put(StoreContract.CartEntry.DELIVERY_CHARGES, merchant.getDeliveryCharge());
//        value.put(StoreContract.CartEntry.MERCHANT_DELIVERY_TYPE, merchant.getDeliveryType());
//        value.put(StoreContract.CartEntry.BUSINESS_TYPE, merchant.getFacet());
//        value.put(StoreContract.CartEntry.OFFER, product.getOffer());
//        value.put(StoreContract.CartEntry.ADDITION_TIMESTAMP, timestamp);
//        value.put(StoreContract.CartEntry.UPDATION_TIMESTAMP, timestamp);
//        value.put(StoreContract.CartEntry.TYPE_ID, product.getTypeId());
//        value.put(StoreContract.CartEntry.SBC_PRICE, product.getSbcPrice());
//        value.put(StoreContract.CartEntry.SBC_OFFER, product.getSbcOffer());
//        value.put(StoreContract.CartEntry.SBC_ENABLED, product.isSbcEnabled());
//        value.put(StoreContract.CartEntry.IS_AUTO_ADDED, product.isAutoAdded());
//        value.put(StoreContract.CartEntry.AUTO_ADDED_HEADER, product.getAutoAddedHeader());
//        value.put(StoreContract.CartEntry.AUTO_ADDED_BODY, product.getAutoAddedBody());
//        value.put(StoreContract.CartEntry.REFERRAL_POINTS, product.getReferralPoints());
//        value.put(StoreContract.CartEntry.PRODUCT_TYPE, product.getProductType());
//        value.put(StoreContract.CartEntry.PRODUCT_SUBTYPE, product.getProductSubtype());
//        value.put(StoreContract.CartEntry.MAPPING_MOV, product.getMappingMov());
//        value.put(StoreContract.CartEntry.BILLBUSTER_PREVIOUSLY_BOUGHT, product.isBillbusterPreviouslyBought());
//        value.put(StoreContract.CartEntry.RENEWAL_DATE, product.getRenewalDate());
//        value.put(StoreContract.CartEntry.IS_SUBSCRIBABLE, product.isSubscribable());
//        value.put(StoreContract.CartEntry.WW_REWARD_POINTS, product.getWinWinRewardPoints());
//        value.put(StoreContract.CartEntry.DELIVERY_BADGE_HEADING, product.getDeliveryBadge() == null ? "" : product.getDeliveryBadge().getText());
//        value.put(StoreContract.CartEntry.DELIVERY_BADGE_SUBHEADING, product.getDeliveryBadge() == null ? "" : product.getDeliveryBadge().getPromiseTime());
//        value.put(StoreContract.CartEntry.SELLER_ID, product.getSellerId());
//        if (!TextUtils.isEmpty(messageInfoTitle)) {
//            value.put(StoreContract.CartEntry.MESSAGE_INFO, messageInfoTitle);
//        }
//
//        StoreProviderUtils.populateProductLeafCategory(value, product);
//        StoreProviderUtils.populateProductMerchantCategories(value, product);
//        StoreProviderUtils.populateProductRootCategories(value, product);
//        Uri uri = contentResolver.insert(StoreContract.CartEntry.CONTENT_URI, value);
//
//        CartCacheData cartCacheData = new CartCacheData(product.getProductID(), currentQuantity + 1, product.getInventory(), false);
//        cartCache.putToCache(product.getProductID(), cartCacheData);
//
//        return uri;
//    }
//
//    /********************************************
//     * NOTIFICATION_ENTRY TABLE OPERATIONS
//     * ********************************************/
//
//    /**
//     * @param offers Inserts new offers in the DB
//     */
//    public void insertOffersIntoDB(List<Offer> offers) {
//        for (Offer offer : offers) {
//
//            DiscountCoupon discountCoupon = new DiscountCoupon();
//            discountCoupon.setCouponCode(NotificationUtil.getCouponCode(offer.getUri()));
//            discountCoupon.setUri(offer.getUri());
//            discountCoupon.setImageUrl(offer.getImageUrl());
//            discountCoupon.setTerms(offer.getTnc());
//
//            ContentValues values = new ContentValues();
//            values.put(StoreContract.NotificationEntry.NOTIFICATION_TITLE, offer.getTitle());
//            values.put(StoreContract.NotificationEntry.NOTIFICATION_TEXT, offer.getDescription());
//            values.put(StoreContract.NotificationEntry.EXPIRY_TIMESTAMP, String.valueOf(offer.getExpiryTimestamp()));
//            values.put(StoreContract.NotificationEntry.DATA, new Gson().toJson(discountCoupon));
//            values.put(StoreContract.NotificationEntry.TYPE, StoreContract.NotificationEntry.NOTIFICATION_TYPE_MERCHANT_OFFER);
//            values.put(StoreContract.NotificationEntry.NOTIFICATION_ID, offer.getId());
//            values.put(StoreContract.NotificationEntry.OFFER_TIMESTAMP, String.valueOf(offer.getOfferTimestamp()));
//            values.put(StoreContract.NotificationEntry.SORT_GROUP, offer.getSortGroup());
//            values.put(StoreContract.NotificationEntry.IS_LOCATION_SPECIFIC, offer.isLocationSpecific() ? StoreContract.NotificationEntry.LOCATION_SPECIFIC : StoreContract.NotificationEntry.NOT_LOCATION_SPECIFIC);
//            Log.m(LOG_TAG, "Row inserted with id " + contentResolver.insert(StoreContract.NotificationEntry.CONTENT_URI, values), CommonLib.Priority.VERY_LOW);
//        }
//    }
//
//    /**
//     * Deletes expired notifications
//     */
//    public void cleanUpExpiredNotificationsAsync() {
//        String where = StoreContract.NotificationEntry.EXPIRY_TIMESTAMP + " < " + System.currentTimeMillis();
//        grofersQueryHandler.startDelete(StoreContract.NotificationEntry.CONTENT_URI, where, null, new GrofersQueryHandler.AsyncDeleteListener() {
//            @Override
//            public void onDeleteComplete(int token, Object cookier, int result) {
//                Log.m(LOG_TAG, result + " rows deleted from notifications table.", CommonLib.Priority.LOW);
//            }
//        });
//    }
//
//    /**
//     * Deletes all notifications
//     */
//    public void cleanUpAllNotifications() {
//        contentResolver.delete(StoreContract.NotificationEntry.CONTENT_URI, null, null);
//    }
//
//    /**
//     * @param id Updates Notification Status to Read
//     */
//    public void updateNotificationReadStatus(int id) {
//        ContentValues values = new ContentValues();
//        values.put(StoreContract.NotificationEntry.IS_READ, StoreContract.NotificationEntry.READ);
//        String where = StoreContract.NotificationEntry._ID + " = ?";
//        String[] selectionArgs = new String[]{Integer.toString(id)};
//        contentResolver.update(StoreContract.NotificationEntry.CONTENT_URI, values, where, selectionArgs);
//    }
//
//    /**
//     * Removes Location Specific Notifications
//     */
//    public void deleteLocationSpecificNotifications() {
//        String where = StoreContract.NotificationEntry.IS_LOCATION_SPECIFIC + " = ?";
//        String[] selectionArgs = new String[]{String.valueOf(StoreContract.NotificationEntry.LOCATION_SPECIFIC)};
//        contentResolver.delete(StoreContract.NotificationEntry.CONTENT_URI, where, selectionArgs);
//    }
//
//    /********************************************
//     * LOCATION_SEARCH_ENTRY TABLE OPERATIONS
//     * ********************************************/
//
//    /**
//     * @param locationCallback Retrieves List of Locations stored in Database
//     */
//    public void retrieveLocalityListAsync(final LocationRetrieveCallback locationCallback) {
//        List<GooglePlacesLocationObject> locationList = new ArrayList<>();
//        String sortOrder = StoreContract.LocalitySearchEntry.TIMESTAMP + " DESC";
//
//        Cursor cursor = contentResolver.query(StoreContract.LocalitySearchEntry.CONTENT_URI, null, null, null, sortOrder);
//
//        if (cursor != null && cursor.moveToFirst()) {
//            do {
//                String loc = cursor.getString(cursor.getColumnIndex(StoreContract.LocalitySearchEntry.LOCALITY_NAME));
//                double lat = cursor.getDouble(cursor.getColumnIndex(StoreContract.LocalitySearchEntry.LATITUDE));
//                double lon = cursor.getDouble(cursor.getColumnIndex(StoreContract.LocalitySearchEntry.LONGITUDE));
//                String city = cursor.getString(cursor.getColumnIndex(StoreContract.LocalitySearchEntry.CITY));
//                String locality = cursor.getString(cursor.getColumnIndex(StoreContract.LocalitySearchEntry.LOCALITY));
//
//                GooglePlacesLocationObject location = new GooglePlacesLocationObject();
//                location.setCached(true);
//                location.setName(loc);
//                location.setLat(String.valueOf(lat));
//                location.setLon(String.valueOf(lon));
//                location.setLocality(locality);
//                location.setCity(city);
//                Address address = new Address();
//                address.setLat(lat);
//                address.setLon(lon);
//                address.setCity(city);
//                address.setLocality(locality);
//                location.setAddress(address);
//                locationList.add(location);
//            } while (cursor.moveToNext());
//
//        }
//
//        if (cursor != null && !cursor.isClosed()) {
//            cursor.close();
//        }
//
//        locationCallback.updateList(locationList);
//    }
//
//    /**
//     * @param localityName
//     * @param city
//     * @param locality
//     * @param latitude
//     * @param longitude
//     * @param timeStamp    Updates or inserts new Search Localities on the Address Page
//     */
//    public void insertOrUpdateLastSearchResults(final String localityName, final String city, final String locality, final String latitude, final String longitude, final long timeStamp) {
//        final String selection = StoreContract.LocalitySearchEntry.LATITUDE + " = ? " + "AND " + StoreContract.LocalitySearchEntry.LONGITUDE + " = ?";
//        final String[] selectionArgs = new String[]{latitude, longitude};
//
//        grofersQueryHandler.startQuery(StoreContract.LocalitySearchEntry.CONTENT_URI, null, selection, selectionArgs, null, new GrofersQueryHandler.QueryListener() {
//            @Override
//            public void onQueryComplete(int token, Object cookie, Cursor cursor) {
//                if (cursor.getCount() == 0) {
//                    try {
//                        insertNewSearch(localityName, city, locality, latitude, longitude, timeStamp);
//                    } catch (Exception e) {
//                        Log.e(LOG_TAG, e, CommonLib.Priority.HIGH);
//                    }
//                } else {
//                    ContentValues values = new ContentValues();
//                    values.put(StoreContract.LocalitySearchEntry.LOCALITY_NAME, localityName);
//                    values.put(StoreContract.LocalitySearchEntry.LATITUDE, latitude);
//                    values.put(StoreContract.LocalitySearchEntry.LONGITUDE, longitude);
//                    values.put(StoreContract.LocalitySearchEntry.TIMESTAMP, Long.toString(timeStamp));
//                    values.put(StoreContract.LocalitySearchEntry.LOCALITY, R.string.locality);
//                    values.put(StoreContract.LocalitySearchEntry.CITY, city);
//                    grofersQueryHandler.startUpdate(StoreContract.LocalitySearchEntry.CONTENT_URI, values, selection, selectionArgs, new GrofersQueryHandler.AsyncUpdateListener() {
//                        @Override
//                        public void onUpdateComplete(int token, Object cookier, int result) {
//
//                        }
//                    });
//                }
//            }
//        });
//    }
//
//    /**
//     * @param localityName
//     * @param city
//     * @param locality
//     * @param latitude
//     * @param longitude
//     * @param timeStamp    Inserts new location searches in the DB
//     */
//    private void insertNewSearch(final String localityName, final String city, final String locality, final String latitude, final String longitude, final long timeStamp) {
//        final String[] min = {""};
//        String[] projection = new String[]{"count(*) as count", "MIN(" + StoreContract.LocalitySearchEntry.TIMESTAMP + ") as min"};
//        grofersQueryHandler.startQuery(StoreContract.LocalitySearchEntry.CONTENT_URI, projection, null, null, null, new GrofersQueryHandler.QueryListener() {
//            @Override
//            public void onQueryComplete(int token, Object cookie, Cursor cursor) {
//                int rowcount;
//                rowcount = cursor.getCount();
//                if (cursor != null) {
//                    if (cursor.moveToFirst()) {
//                        if (cursor.getColumnIndex("count") >= 0 && cursor.getColumnIndex("min") >= 0) {
//                            rowcount = cursor.getInt(cursor.getColumnIndex("count"));
//                            min[0] = cursor.getString(cursor.getColumnIndex("min"));
//                        } else {
//                            rowcount = 0;
//                        }
//                    }
//                }
//                if (cursor != null && !cursor.isClosed()) {
//                    cursor.close();
//                }
//
//                ContentValues values = new ContentValues();
//                values.put(StoreContract.LocalitySearchEntry.LOCALITY_NAME, localityName);
//                values.put(StoreContract.LocalitySearchEntry.LATITUDE, latitude);
//                values.put(StoreContract.LocalitySearchEntry.LONGITUDE, longitude);
//                values.put(StoreContract.LocalitySearchEntry.TIMESTAMP, Long.toString(timeStamp));
//                values.put(StoreContract.LocalitySearchEntry.LOCALITY, locality);
//                values.put(StoreContract.LocalitySearchEntry.CITY, city);
//
//                if (rowcount >= 5) {
//                    String selection = StoreContract.LocalitySearchEntry.TIMESTAMP + " = ?";
//                    String[] selectionArgs = {String.valueOf(min[0])};
//                    Uri updateUri = StoreContract.LocalitySearchEntry.CONTENT_URI;
//
//
//                    try {
//                        grofersQueryHandler.startUpdate(updateUri, values, selection, selectionArgs, new GrofersQueryHandler.AsyncUpdateListener() {
//                            @Override
//                            public void onUpdateComplete(int token, Object cookier, int result) {
//
//                            }
//                        });
//                    } catch (Exception e) {
//                        Log.e(AddressUtils.class.getSimpleName(), e, CommonLib.Priority.HIGH);
//                    }
//
//                } else {
//                    Uri insertUri = StoreContract.LocalitySearchEntry.CONTENT_URI;
//                    try {
//                        grofersQueryHandler.startInsert(insertUri, values, new GrofersQueryHandler.AsyncInsertListener() {
//                            @Override
//                            public void onInsertComplete(int token, Object cookie) {
//
//                            }
//                        });
//                    } catch (Exception e) {
//                        Log.e(AddressUtils.class.getSimpleName(), e, CommonLib.Priority.HIGH);
//                    }
//                }
//            }
//        });
//    }
//
//    /********************************************
//     * PRODUCT_ENTRY TABLE OPERATIONS
//     * ********************************************/
//
//
//    public Product getMembershipProductInCart(String membershipSku) {
//        String selection = StoreContract.CartEntry.TYPE_ID + " = ?";
//        String[] selectionArgs = new String[]{membershipSku};
//        Cursor cursor = contentResolver.query(StoreContract.CartEntry.CONTENT_URI, null, selection, selectionArgs, null);
//        if (cursor != null && cursor.moveToFirst()) {
//            Product merchantProduct = new Product(cursor);
//            cursor.close();
//            return merchantProduct;
//        }
//        closeCursor(cursor);
//        return null;
//    }
//
//    public void readLocalCartSynchronously(RemoteConfigUtils remoteConfigUtils, boolean isUserAMember, ReadCartCallback readCartCallback) {
//        Cursor cursor = retrieveAllProductsInCart();
//
//        ArrayList<Items> itemsForCartToRender = new ArrayList<>(cursor.getCount());
//        Map<String, CartMerchant> merchantMap = new HashMap<>();
//        Cart cartToRender = new Cart();
//        int totalCost = 0;
//        int deliveryCost = 0;
//        int totalMrp = 0;
//
//        // Used for checking multiple membership skus in cart
//        int numOfMembershipSku = 0;
//
//        cartToRender.setId(CartUtils.getCartId());
//        while ((cursor.moveToNext())) {
//            try {
//                Items itemForCartToRender = new Items(cursor);
//                Product product = new Product(cursor);
//                boolean isSBCProduct = product.isSbcEnabled();
//                int quantity = product.getQuantity();
//                float productPrice = product.getPrice();
//                float productSbcPrice = product.getSbcPrice();
//                float mrp = product.getMrp();
//                float price = isUserAMember && isSBCProduct ? productSbcPrice : productPrice;
//                String merchantId = cursor.getString(cursor.getColumnIndex(StoreContract.CartEntry.MERCHANT_ID));
//
//                CartMerchant cartMerchant;
//
//                if (!merchantMap.containsKey(merchantId)) {
//                    String merchantFacet = cursor.getString(cursor.getColumnIndex(StoreContract.CartEntry.BUSINESS_TYPE));
//                    cartMerchant = new CartMerchant();
//                    cartMerchant.setMerchantId(merchantId);
//                    cartMerchant.setName(cursor.getString(cursor.getColumnIndex(StoreContract.CartEntry.MERCHANT_NAME)));
//                    cartMerchant.setFacet(merchantFacet);
//                    cartMerchant.setDeliveryCharges(cursor.getInt(cursor.getColumnIndex(StoreContract.CartEntry.DELIVERY_CHARGES)));
//                    cartMerchant.setChainId(cursor.getInt(cursor.getColumnIndex(StoreContract.CartEntry.CHAIN_ID)));
//                    cartMerchant.setDeliveryType(cursor.getString(cursor.getColumnIndex(StoreContract.CartEntry.MERCHANT_DELIVERY_TYPE)));
//
//                    if (CommonLib.MerchantGroup.VALUE.equals(merchantFacet)) {
//                        cartToRender.setHasValueMerchant(true);
//                    }
//
//                    if (cartMerchant.isFixedDelivery())
//                        cartMerchant.setMinOrder(Integer.MAX_VALUE);
//                    else
//                        cartMerchant.setMinOrder(cursor.getInt(cursor.getColumnIndex(StoreContract.CartEntry.MIN_ORDER)));
//
//                    merchantMap.put(merchantId, cartMerchant);
//                } else {
//                    cartMerchant = merchantMap.get(merchantId);
//                }
//                cartMerchant.setTotalAmount(quantity * price + cartMerchant.getTotalAmount());
//                cartMerchant.setTotalMrp(quantity * product.getMrp() + cartMerchant.getTotalMrp());
//                cartMerchant.setTotalGrofersPrice(quantity * productPrice + cartMerchant.getTotalGrofersPrice());
//                cartMerchant.setTotalSbcPrice(quantity * (isSBCProduct ? productSbcPrice : productPrice) + cartMerchant.getTotalSbcPrice());
//
//                /**
//                 * To tackle the case where only some cart entries might have merchant details,
//                 * which results in an api call (and eventual cart reload) when those items are removed
//                 */
//                String merchantFacet = cursor.getString(cursor.getColumnIndex(StoreContract.CartEntry.BUSINESS_TYPE));
//                if (CommonLib.isInvalidMerchant(cartMerchant) && !TextUtils.isEmpty(merchantFacet)) {
//                    cartMerchant.setFacet(merchantFacet);
//                    cartMerchant.setDeliveryCharges(cursor.getInt(cursor.getColumnIndex(StoreContract.CartEntry.DELIVERY_CHARGES)));
//                    cartMerchant.setDeliveryType(cursor.getString(cursor.getColumnIndex(StoreContract.CartEntry.MERCHANT_DELIVERY_TYPE)));
//                    cartMerchant.setUpdateAllCartEntries(true);
//                    if (CommonLib.MerchantGroup.VALUE.equals(merchantFacet)) {
//                        cartToRender.setHasValueMerchant(true);
//                    }
//                }
//
//                totalCost += quantity * price;
//                totalMrp += quantity * mrp;
//                if (cartMerchant.getProducts() == null) {
//                    cartMerchant.setProducts(new ArrayList<>());
//                    cartMerchant.setHighlightedProducts(new ArrayList<>());
//                }
//
//                if (ProductUtils.isMembershipSKU(product, remoteConfigUtils)) {
//                    cartMerchant.getHighlightedProducts().add(0, product);
//                    cartMerchant.setMembershipMerchant(true);
//
//                    // Checking for multiple membership skus in cart
//                    numOfMembershipSku++;
//                } else if (ProductUtils.isRewardProductSKU(product, remoteConfigUtils)) {
//                    cartToRender.setRewardProductAdded(true);
//                    cartMerchant.getHighlightedProducts().add(product);
//                } else if (ProductUtils.isBillbusterSKU(product, remoteConfigUtils)) {
//                    cartToRender.setBillbusterAdded(true);
//                    if (ListUtils.isValidList(cartMerchant.getHighlightedProducts()) && ProductUtils.isMembershipSKU(cartMerchant.getHighlightedProducts().get(0), remoteConfigUtils)) {
//                        // Show billbuster product after SBC
//                        cartMerchant.getHighlightedProducts().add(1, product);
//                    } else {
//                        cartMerchant.getHighlightedProducts().add(0, product);
//                    }
//                } else if (CommonLib.GROUP_BUYING_DEAL.equals(product.getProductType())) {
//                    cartMerchant.getHighlightedProducts().add(product);
//                } else {
//                    cartMerchant.getProducts().add(product);
//                }
//
//                itemsForCartToRender.add(itemForCartToRender);
//
//                if (!cartToRender.isAutoAddedProductPresent()) {
//                    cartToRender.setAutoAddedProductPresent(product.isAutoAdded());
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(LOG_TAG, e, CommonLib.Priority.HIGH);
//            }
//
//
//            // Send multiple membership skus in cart, to fabric
//            if (numOfMembershipSku > 1) {
//                Log.e(LOG_TAG, numOfMembershipSku + " Membership SKUs found in cart !!", CommonLib.Priority.VERY_HIGH);
//            }
//        }
//
//        for (Map.Entry<String, CartMerchant> cartMerchantEntry : merchantMap.entrySet()) {
//            CartMerchant cartMerchant = cartMerchantEntry.getValue();
//            if (cartMerchant.getTotalAmount() < cartMerchant.getMinOrder()) {
//                deliveryCost += cartMerchantEntry.getValue().getDeliveryCharges();
//            }
//        }
//
//        cartToRender.setPricing(getPricing(totalMrp, totalCost, deliveryCost));
//        cartToRender.setItems(itemsForCartToRender);
//        cartToRender.setMerchantMap(merchantMap);
//        cursor.close();
//
//        readCartCallback.afterLocalCartRead(cartToRender);
//    }
//
//    private Pricing getPricing(int totalMrp, int totalCost, int deliveryCost) {
//        Pricing pricing = new Pricing();
//        pricing.setTotalItemCost(totalCost);
//        pricing.setNetPayableAmount(totalCost + deliveryCost);
//        pricing.setDeliveryCost(deliveryCost);
//        pricing.setTotalMRP(totalMrp);
//        pricing.setTotalDiscount(totalMrp - totalCost);
//        return pricing;
//    }
//
//    public Cursor retrieveVariantsByMappingId(String[] mappingIds) {
//        int mappingIdCount = mappingIds.length;
//        String selection = StoreContract.CartEntry._ID + " IN (";
//        StringBuilder inList = new StringBuilder(mappingIdCount * 2);
//        for (int currentMappingIdCounter = 0; currentMappingIdCounter < mappingIdCount; currentMappingIdCounter++) {
//            if (currentMappingIdCounter > 0) {
//                inList.append(",");
//            }
//            inList.append("?");
//        }
//        selection = selection + inList.toString() + ")";
//        String[] selectionArgs = mappingIds;
//        String[] projection = new String[]{
//                StoreContract.CartEntry.QUANTITY,
//                StoreContract.CartEntry._ID,
//        };
//        String sortOrder = StoreContract.CartEntry.UPDATION_TIMESTAMP + " DESC";
//        return retrieveProductsInCart(projection, selection, selectionArgs, sortOrder);
//    }
//
//    public Cursor retrieveQtyMrpPriceSbcEnabledSbcPrice() {
//        String[] projection = new String[]{
//                StoreContract.CartEntry.QUANTITY,
//                StoreContract.CartEntry.PRICE,
//                StoreContract.CartEntry.MRP,
//                StoreContract.CartEntry.SBC_ENABLED,
//                StoreContract.CartEntry.SBC_PRICE
//        };
//        return retrieveProductsInCart(projection, null, null, null);
//    }
//
//    public Cursor retrieveProductQuantitiesInCartByTypeId(long typeId) {
//        String[] projection = new String[]{
//                StoreContract.CartEntry.QUANTITY,
//        };
//        String selection = StoreContract.CartEntry.TYPE_ID + " = ?";
//        String[] selectionArgs = {String.valueOf(typeId)};
//        return retrieveProductsInCart(projection, selection, selectionArgs, null);
//    }
//
//    public Cursor retrieveMappingIdsInCart() {
//        String[] projection = new String[]{
//                StoreContract.CartEntry._ID,
//        };
//        return retrieveProductsInCart(projection, null, null, null);
//    }
//
//    @NotNull
//    public int getReferralPointsInCart() {
//        String[] projection = new String[]{"sum(" + StoreContract.CartEntry.REFERRAL_POINTS + ")"};
//        Cursor cursor = contentResolver.query(StoreContract.CartEntry.CONTENT_URI, projection, null, null, null);
//
//        if (cursor != null && cursor.getCount() > 0 && cursor.moveToFirst()) {
//            int referralPoints = cursor.getInt(0);
//            closeCursor(cursor);
//            return referralPoints;
//        } else {
//            closeCursor(cursor);
//            return 0;
//        }
//    }
//
//    public void clearFreeStoreProductsOnly() {
//        String where = StoreContract.CartEntry.REFERRAL_POINTS + " > 0";
//        contentResolver.delete(StoreContract.CartEntry.CONTENT_URI, where, null);
//    }
//
//    //returns pair of quantity and inventory
//    public Pair<Integer, Integer> getQuantityInventoryFromDB(long productId) {
//        Cursor cursor = retrieveMessageQtyOfProducts(productId);
//        int quantityOfProductInCart = 0;
//        int inventoryOfProductInCart = -1;
//
//        if (cursor != null) {
//            if (cursor.moveToNext()) {
//                quantityOfProductInCart = cursor.getInt(cursor.getColumnIndex(StoreContract.CartEntry.QUANTITY));
//                inventoryOfProductInCart = cursor.getInt(cursor.getColumnIndex(StoreContract.CartEntry.INVENTORY));
//            }
//            cursor.close();
//        }
//
//        if (quantityOfProductInCart != 0) {
//            CartCacheData cartCacheData = new CartCacheData(productId, quantityOfProductInCart, inventoryOfProductInCart, false);
//            cartCache.putToCache(productId, cartCacheData);
//        }
//
//        return new Pair<>(quantityOfProductInCart, inventoryOfProductInCart);
//    }
//
//    public int getQuantityFromDB(long productId) {
//        Cursor cursor = retrieveMessageQtyOfProducts(productId);
//        int quantityOfProductInCart = 0;
//
//        if (cursor != null) {
//            if (cursor.moveToNext()) {
//                quantityOfProductInCart = cursor.getInt(cursor.getColumnIndex(StoreContract.CartEntry.QUANTITY));
//            }
//            cursor.close();
//        }
//
//        return quantityOfProductInCart;
//    }
//
//    public boolean checkForProductWithTypeIds(String[] typeIds) {
//        String[] projection = new String[]{
//                StoreContract.CartEntry.QUANTITY,
//        };
//        String selection = StoreContract.CartEntry.TYPE_ID + " = ?";
//        String[] selectionArgs = typeIds;
//        Cursor cursor = retrieveProductsInCart(projection, selection, selectionArgs, null);
//
//        if (cursor != null) {
//            if (cursor.moveToNext()) {
//                // found some product with given typeIds, return true
//                cursor.close();
//                return true;
//            }
//            cursor.close();
//            return false;
//        }
//
//        return false;
//    }
//
//    public boolean checkForProductWithProductId(String productId) {
//        String[] projection = new String[]{
//                StoreContract.CartEntry.QUANTITY,
//        };
//        String selection = StoreContract.CartEntry.PRODUCT_ID + " = ?";
//        String[] selectionArgs = {productId};
//        Cursor cursor = retrieveProductsInCart(projection, selection, selectionArgs, null);
//
//        if (cursor != null) {
//            if (cursor.moveToNext()) {
//                // found product with given productId, return true
//                cursor.close();
//                return true;
//            }
//            cursor.close();
//            return false;
//        }
//
//        return false;
//    }
//}
