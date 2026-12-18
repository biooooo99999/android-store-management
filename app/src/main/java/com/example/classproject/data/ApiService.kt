package com.example.classproject.data

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("Product/findAllProduct")
    suspend fun getProducts(): List<Product>

    @POST("Product/addProduct")
    suspend fun addProduct(@Body product: Product): Response<ResponseBody>

    @Headers("Content-Type: application/json")
    @POST("Product/deleteProduct/{productID}")
    suspend fun deleteProduct(@Path("productID") productID: String): Response<ResponseBody>


    @GET("Client/findAllClient")
    suspend fun getClients(): List<Client>

    @POST("Client/addClient")
    suspend fun addClient(@Body client: Client): Response<ResponseBody>

    @Headers("Content-Type: application/json")
    @POST("Client/deleteClient/{clientID}")
    suspend fun deleteClient(@Path("clientID") clientID: String): Response<ResponseBody>

    @GET("Employee/findAllEmployee")
    suspend fun getEmployees(): List<Employee>

    @POST("Employee/addEmployee")
    suspend fun addEmployee(@Body employee: Employee): Response<ResponseBody>

    @Headers("Content-Type: application/json")
    @POST("Employee/deleteEmployee/{employeeID}")
    suspend fun deleteEmployee(@Path("employeeID") employeeID: String): Response<ResponseBody>


    @POST("Purchase/addPurchase")
    suspend fun addPurchase(@Body purchase: Purchase): Response<ResponseBody>

    @GET("Purchase/findAllPurchaseClt/{clientID}")
    suspend fun getPurchasesByClient(@Path("clientID") clientID: String): List<Purchase>

    @POST("Purchase/addPurchaseDetails")
    suspend fun addPurchaseDetails(@Body details: PurchaseDetails): Response<ResponseBody>



}