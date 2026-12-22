package ep.rest

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

object BookService {

    interface RestApi {

        companion object {
            // TODO: Nastavite posredovanje števil vrat v programu VirtualBox
            const val URL = "http://10.10.10.122/netbeans/mvc-rest/api/"
//            const val URL = "http://10.0.2.2:8080/netbeans/mvc-rest/api/"
        }

        @GET("books")
        suspend fun getAll(): List<Book>

        @DELETE("books/{id}")
        suspend fun delete(@Path("id") id: Int): Unit

        @GET("books/{id}")
        suspend fun get(@Path("id") id: Int): Book

        @FormUrlEncoded
        @POST("books")
        suspend fun insert(
            @Field("author") author: String,
            @Field("title") title: String,
            @Field("price") price: Double,
            @Field("year") year: Int,
            @Field("description") description: String
        ): Response<Unit>
        // vrnemo Response<Unit> ker bi radi sami prebrali polje Location iz odgovora

        @FormUrlEncoded
        @PUT("books/{id}")
        suspend fun update(
            @Path("id") id: Int,
            @Field("author") author: String,
            @Field("title") title: String,
            @Field("price") price: Double,
            @Field("year") year: Int,
            @Field("description") description: String
        ): Unit
    }

    val instance: RestApi by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(RestApi.URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(RestApi::class.java)
    }
}
