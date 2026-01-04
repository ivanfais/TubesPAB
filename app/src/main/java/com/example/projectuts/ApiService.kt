package com.example.projectuts

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Body
import retrofit2.http.Path

data class HelloResponse(
    val message: String,
    val time: String
)

data class Book(
    val id: String,
    val judul: String,
    val pengarang: String,
    val tahun: String,
    val penerbit: String
)

data class BooksResponse(
    val data: List<Book>
)

data class CreateBookRequest(
    val id: String,
    val judul: String,
    val pengarang: String,
    val tahun: String,
    val penerbit: String
)

interface ApiService {
    @GET("api/hello")
    suspend fun getHello(): HelloResponse

    @GET("api/books")
    suspend fun getBooks(): BooksResponse

    @GET("api/books/{id}")
    suspend fun getBook(@Path("id") id: String): Book

    @POST("api/books")
    suspend fun createBook(@Body body: CreateBookRequest): Book

    @PUT("api/books/{id}")
    suspend fun updateBook(@Path("id") id: String, @Body body: CreateBookRequest): Book

    @DELETE("api/books/{id}")
    suspend fun deleteBook(@Path("id") id: String)

    @DELETE("api/books")
    suspend fun clearAllBooks()
}


