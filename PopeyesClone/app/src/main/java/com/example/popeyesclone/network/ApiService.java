package com.example.popeyesclone.network;

import com.example.popeyesclone.model.AddressSuggestion;
import com.example.popeyesclone.model.BannerResponse;
import com.example.popeyesclone.model.CategoryResponse;
import com.example.popeyesclone.model.CartItem;
import com.example.popeyesclone.model.CartResponse;
import com.example.popeyesclone.model.CouponRequest;
import com.example.popeyesclone.model.CouponResponse;
import com.example.popeyesclone.model.LoginRequest;
import com.example.popeyesclone.model.LoginResponse;
import com.example.popeyesclone.model.PromotionDetailResponse;
import com.example.popeyesclone.model.PromotionResponse;
import com.example.popeyesclone.model.ProductDetailResponse;
import com.example.popeyesclone.model.ProductResponse;
import com.example.popeyesclone.model.RegisterRequest;
import com.example.popeyesclone.model.RegisterResponse;
import com.example.popeyesclone.model.OrderRequest;
import com.example.popeyesclone.model.OrderResponse;
import com.example.popeyesclone.model.OrderDetailResponse;
import com.example.popeyesclone.model.OrderHistoryResponse;
import com.example.popeyesclone.model.ProfileResponse;
import com.example.popeyesclone.model.CouponListResponse;
import com.example.popeyesclone.model.StoreListResponse;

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
    Call<java.util.Map<String, String>> updateCartQuantity(@Body com.example.popeyesclone.model.CartUpdateRequest request);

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
