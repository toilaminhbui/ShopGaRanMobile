package com.example.popeyesclone.core.network;

import com.example.popeyesclone.address.AddressSuggestion;
import com.example.popeyesclone.home.BannerResponse;
import com.example.popeyesclone.menu.CategoryResponse;
import com.example.popeyesclone.cart.CartItem;
import com.example.popeyesclone.cart.CartResponse;
import com.example.popeyesclone.cart.CouponRequest;
import com.example.popeyesclone.cart.CouponResponse;
import com.example.popeyesclone.auth.LoginRequest;
import com.example.popeyesclone.auth.LoginResponse;
import com.example.popeyesclone.promotion.PromotionDetailResponse;
import com.example.popeyesclone.promotion.PromotionResponse;
import com.example.popeyesclone.menu.ProductDetailResponse;
import com.example.popeyesclone.menu.ProductResponse;
import com.example.popeyesclone.auth.RegisterRequest;
import com.example.popeyesclone.auth.RegisterResponse;
import com.example.popeyesclone.order.OrderRequest;
import com.example.popeyesclone.order.OrderResponse;
import com.example.popeyesclone.order.OrderDetailResponse;
import com.example.popeyesclone.order.OrderHistoryResponse;
import com.example.popeyesclone.profile.ProfileResponse;
import com.example.popeyesclone.voucher.CouponListResponse;
import com.example.popeyesclone.store.StoreListResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.Path;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Query;

import com.example.popeyesclone.cart.CartUpdateRequest;
import com.example.popeyesclone.profile.User;
public interface ApiService {

    @Headers("User-Agent: PopeyesCloneAndroid/1.0")
    @GET("https://nominatim.openstreetmap.org/search")
    Call<java.util.List<AddressSuggestion>> searchAddress(
            @Query("q") String query,
            @Query("format") String format,
            @Query("addressdetails") int addressDetails,
            @Query("limit") int limit
    );

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/auth/register")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    @GET("api/banners/home")
    Call<BannerResponse> getHomeBanners();

    @GET("api/categories")
    Call<CategoryResponse> getCategories();

    @GET("api/cart")
    Call<CartResponse> getCart();

    @POST("api/cart/add")
    Call<CartResponse> addToCart(@Body CartItem cartItem);

    @PUT("api/cart/update")
    Call<java.util.Map<String, String>> updateCartQuantity(@Body com.example.popeyesclone.cart.CartUpdateRequest request);

    @POST("api/coupons/check")
    Call<CouponResponse> checkCoupon(@Body CouponRequest request);

    @GET("api/promotions")
    Call<PromotionResponse> getPromotions();

    @GET("api/promotions/{slug}")
    Call<PromotionDetailResponse> getPromotionDetail(@Path(value = "slug", encoded = true) String encodedSlug);

    @GET("api/products")
    Call<ProductResponse> getProducts(
            @Query("category_slug") String categorySlug,
            @Query("limit") int limit
    );

    @GET("api/products/{id}")
    Call<ProductDetailResponse> getProductDetail(@Path("id") String productId);

    @POST("api/orders")
    Call<OrderResponse> createOrder(@Body OrderRequest request);

    @GET("api/orders/{id}")
    Call<OrderDetailResponse> getOrderDetail(@Path("id") String orderId);

    @GET("api/orders/history/{phone_number}")
    Call<OrderHistoryResponse> getOrderHistory(@Path("phone_number") String phoneNumber);

    @Multipart
    @PUT("api/auth/profile")
    Call<ProfileResponse> updateProfile(
            @Part("full_name") okhttp3.RequestBody fullName,
            @Part("gender") okhttp3.RequestBody gender,
            @Part("birthDay") okhttp3.RequestBody birthDay,
            @Part("birthMonth") okhttp3.RequestBody birthMonth,
            @Part("birthYear") okhttp3.RequestBody birthYear
    );

    @GET("api/coupons")
    Call<CouponListResponse> getCoupons();

    @GET("api/stores")
    Call<StoreListResponse> getStores();

    @GET("api/products")
    Call<ProductResponse> getProductsOfCategory(@Query("category_slug") String categorySlug);

    @retrofit2.http.DELETE("api/cart/{cartId}")
    Call<java.util.Map<String, String>> deleteCartItem(@retrofit2.http.Path("cartId") String cartId);
}
