package ed.maevski.hwwach.data.remote.api

import ed.maevski.hwwach.data.remote.model.org.CreatePersonRequest
import ed.maevski.hwwach.data.remote.model.org.PersonBriefDto
import ed.maevski.hwwach.data.remote.model.user.UserResponseDto
import ed.maevski.hwwach.data.remote.model.org.GrantPersonAccessRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** TS-сервис с токеном: люди организации, профиль, просьба «я МОЛ» */
interface OrgTokensApi {
    @GET("/persons")
    suspend fun getPersons(): Response<List<PersonBriefDto>>

    /** Человек без учётной записи: числится в организации, войти сможет позже (заявка → привязка к нему) */
    @POST("/persons")
    suspend fun createPerson(@Body body: CreatePersonRequest): Response<PersonBriefDto>

    @GET("/persons/directory")
    suspend fun getEmployeeDirectory(): Response<List<PersonBriefDto>>

    @PUT("/persons/{id}")
    suspend fun updatePerson(
        @Path("id") id: String,
        @Body body: CreatePersonRequest,
    ): Response<PersonBriefDto>

    @POST("/accounts")
    suspend fun grantPersonAccess(@Body body: GrantPersonAccessRequest): Response<Unit>

    @GET("/auth/me")
    suspend fun me(): Response<UserResponseDto>

    @POST("/persons/me/mol-request")
    suspend fun requestMol(): Response<Unit>
}
