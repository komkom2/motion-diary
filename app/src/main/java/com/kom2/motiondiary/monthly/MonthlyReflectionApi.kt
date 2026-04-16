package com.kom2.motiondiary.monthly

import retrofit2.http.Body
import retrofit2.http.POST

interface MonthlyReflectionApi {

    @POST("generateMonthlyReflection")
    suspend fun generateMonthlyReflection(
        @Body request: MonthlyReflectionRequest
    ): MonthlyReflectionResponse
}
