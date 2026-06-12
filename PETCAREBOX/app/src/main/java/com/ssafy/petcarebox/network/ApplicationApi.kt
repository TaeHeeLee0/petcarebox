package com.ssafy.petcarebox.network

import com.ssafy.petcarebox.dto.BookedReservationResponse
import com.ssafy.petcarebox.dto.Comment
import com.ssafy.petcarebox.dto.CommentCreateRequest
import com.ssafy.petcarebox.dto.CreateOrderRequest
import com.ssafy.petcarebox.dto.CreateOrderResponse
import com.ssafy.petcarebox.dto.CreateReservationRequest
import com.ssafy.petcarebox.dto.CreateReservationResponse
import com.ssafy.petcarebox.dto.FcmTokenUpsertRequest
import com.ssafy.petcarebox.dto.JoinRequest
import com.ssafy.petcarebox.dto.LoginRequest
import com.ssafy.petcarebox.dto.LoginResponse
import com.ssafy.petcarebox.dto.OrderDetailResponse
import com.ssafy.petcarebox.dto.Pet
import com.ssafy.petcarebox.dto.Product
import com.ssafy.petcarebox.dto.ProductReviewSummaryResponse
import com.ssafy.petcarebox.dto.ReservationDto
import com.ssafy.petcarebox.dto.ReservationItemDto
import com.ssafy.petcarebox.dto.Store
import com.ssafy.petcarebox.dto.UpdateReservationStatusRequest
import com.ssafy.petcarebox.dto.UserOrderDetail
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.*


interface ApplicationApi {
    // 서버 Controller: @PostMapping("/api/v1/auth/login")
    @POST("api/v1/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @GET("api/v1/auth/check")
    fun checkId(@Query("id") id: String): Call<Boolean>

    @POST("api/v1/auth/join")
    fun join(@Body request: JoinRequest): Call<String>

    // 전체 상품 목록 가져오기
    @GET("api/v1/products")
    fun getProducts(): Call<List<Product>>

    @GET("api/v1/products/{id}")
    fun getProduct(@Path("id") id: Int): Call<Product>

    // 주문 생성 (POST)
    @POST("api/v1/orders")
    fun createOrder(@Body request: CreateOrderRequest): Call<CreateOrderResponse>

    @GET("api/v1/orders")
    fun getOrders(@Query("userId") userId: String): Call<List<UserOrderDetail>>

    // 특정 주문의 상세 내역 가져오기 (재주문용)
    @GET("api/v1/orders/{orderId}")
    fun getOrderDetail(@Path("orderId") orderId: Int): Call<OrderDetailResponse>

    // 매장 목록 가져오기
    @GET("api/v1/stores")
    fun getStores(): Call<List<Store>>


    //리뷰
    // [ApplicationApi.kt] 에 추가
    @POST("api/v1/products/{id}/comments")
    fun registerComment(@Path("id") id: Long, @Body request: CommentCreateRequest): Call<Void>

    @DELETE("api/v1/comments/{id}")
    fun deleteReview(@Path("id") id: Long): Call<Void>

    @GET("api/v1/products/{id}/comments")
    fun getComments(@Path("id") id: Long): Call<List<Comment>>

    //펫추가
    @GET("/api/v1/pet/{ownerId}")
    fun getPets(@Path("ownerId") ownerId: String): Call<List<Pet>>

    // [추가] 반려동물 수정
    @PUT("/api/v1/pet")
    fun updatePet(@Body pet: Pet): Call<Void>

    // [추가] 반려동물 삭제
    @DELETE("/api/v1/pet/{id}")
    fun deletePet(@Path("id") id: Int): Call<Void>

    @POST("/api/v1/pet")
    fun addPet(@Body pet: Pet): Call<Void>

    //NFC예약
    @POST("api/v1/reservations")
    fun createReservation(
        @Body request: CreateReservationRequest
    ): Call<CreateReservationResponse>

    //예약조회
    @GET("api/v1/reservations/booked")
    fun getBookedReservation(
        @Query("userId") userId: String,
        @Query("storeId") storeId: Long
    ): Call<BookedReservationResponse>

    //병원 예약
    // 예약 리스트(유저별)
    @GET("api/v1/reservations")
    fun getReservations(@Query("userId") userId: String): Call<List<ReservationDto>>

    // 예약 아이템(지금 병원예약은 [] 나올 수 있음)
    @GET("api/v1/reservations/{reservationId}/items")
    fun getReservationItems(@Path("reservationId") reservationId: Long): Call<List<ReservationItemDto>>

    // 상태 변경(필요하면)
    @PUT("api/v1/reservations/status")
    fun updateReservationStatus(@Body req: UpdateReservationStatusRequest): Call<Void>


    @POST("api/users/fcm-token")
    fun upsertFcmToken(@Body req: FcmTokenUpsertRequest): Call<Void>

}