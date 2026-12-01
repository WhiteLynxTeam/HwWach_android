package ed.maevski.hwwach.di

import ed.maevski.hwwach.BuildConfig
import ed.maevski.hwwach.data.remote.api.AdminApi
import ed.maevski.hwwach.data.remote.api.AssetApi
import ed.maevski.hwwach.data.remote.api.PhotosApi
import ed.maevski.hwwach.data.remote.api.UserApi
import ed.maevski.hwwach.data.remote.api.UserTokensApi
import ed.maevski.hwwach.data.remote.interceptor.TokenAuthenticator
import ed.maevski.hwwach.data.remote.interceptor.TokenInterceptor
import ed.maevski.hwwach.domain.irepositories.ITokensRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideTokenInterceptor(
        tokensRepository: ITokensRepository
    ): TokenInterceptor = TokenInterceptor(tokensRepository)

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        tokensRepository: ITokensRepository,
        @Named("auth") userApi: UserApi
    ): TokenAuthenticator = TokenAuthenticator(tokensRepository, userApi)

    // --- OkHttp Clients ---

    @Provides
    @Singleton
    @UploadOkHttpClient
    fun provideUploadOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    /**
     * Клиент для «пробуждения» серверов на Render: холодный старт занимает до минуты.
     * Одна попытка — до 20 с, общий лимит ожидания (~90 с) держит ServerWarmupRepositoryImpl.
     * Логирование тела не нужно.
     */
    @Provides
    @Singleton
    @WarmupOkHttpClient
    fun provideWarmupOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

    /** Клиент без токена — для запросов, где авторизация не нужна (login, register) */
    @Provides
    @Singleton
    @NoTokenOkHttpClient
    fun provideNoTokenOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    private val tokenLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /** Клиент с токеном — для запросов, где нужна авторизация */
    @Provides
    @Singleton
    @TokenOkHttpClient
    fun provideTokenOkHttpClient(
        tokenInterceptor: TokenInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(tokenInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor { chain ->
                // Справочник содержит персональные данные, а выдача доступа — временный пароль.
                val request = chain.request()
                val resource = request.url.pathSegments.firstOrNull()
                if (resource == "persons" || resource == "accounts") {
                    chain.proceed(request)
                } else {
                    tokenLoggingInterceptor.intercept(chain)
                }
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    // --- Retrofit instances ---

    /** TS-сервис, порт :3033, без токена — регистрация, логин */
    @Provides
    @Singleton
    @Named("auth")
    fun provideAuthRetrofit(@NoTokenOkHttpClient okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_AUTH_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    /** TS-сервис, порт :3033, с токеном — профиль, logout и т.д. */
    @Provides
    @Singleton
    @Named("user_token")
    fun provideUserTokensRetrofit(@TokenOkHttpClient okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_AUTH_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    /** Go-сервис, порт :8080, с токеном — фото, устройства, карточки */
    @Provides
    @Singleton
    @Named("api")
    fun provideApiRetrofit(@TokenOkHttpClient okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_MAIN_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // --- API interfaces ---

    @Provides
    @Singleton
    @Named("auth")
    fun provideUserApi(@Named("auth") retrofit: Retrofit): UserApi =
        retrofit.create(UserApi::class.java)

    @Provides
    @Singleton
    @Named("user_token")
    fun provideUserTokensApi(@Named("user_token") retrofit: Retrofit): UserTokensApi =
        retrofit.create(UserTokensApi::class.java)

    @Provides
    @Singleton
    @Named("user_token")
    fun provideAdminApi(@Named("user_token") retrofit: Retrofit): AdminApi =
        retrofit.create(AdminApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun providePhotosApi(@Named("api") retrofit: Retrofit): PhotosApi =
        retrofit.create(PhotosApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideAssetApi(@Named("api") retrofit: Retrofit): AssetApi =
        retrofit.create(AssetApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideLocationApi(@Named("api") retrofit: Retrofit): ed.maevski.hwwach.data.remote.api.LocationApi =
        retrofit.create(ed.maevski.hwwach.data.remote.api.LocationApi::class.java)

    @Provides
    @Singleton
    @Named("auth")
    fun provideOrgApi(@Named("auth") retrofit: Retrofit): ed.maevski.hwwach.data.remote.api.OrgApi =
        retrofit.create(ed.maevski.hwwach.data.remote.api.OrgApi::class.java)

    @Provides
    @Singleton
    @Named("user_token")
    fun provideOrgTokensApi(@Named("user_token") retrofit: Retrofit): ed.maevski.hwwach.data.remote.api.OrgTokensApi =
        retrofit.create(ed.maevski.hwwach.data.remote.api.OrgTokensApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideAssetRolesApi(@Named("api") retrofit: Retrofit): ed.maevski.hwwach.data.remote.api.AssetRolesApi =
        retrofit.create(ed.maevski.hwwach.data.remote.api.AssetRolesApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideCategoryApi(@Named("api") retrofit: Retrofit): ed.maevski.hwwach.data.remote.api.CategoryApi =
        retrofit.create(ed.maevski.hwwach.data.remote.api.CategoryApi::class.java)
}
