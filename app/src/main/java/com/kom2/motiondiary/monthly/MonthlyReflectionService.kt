package com.kom2.motiondiary.monthly

import com.google.gson.Gson
import com.kom2.motiondiary.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MonthlyReflectionService {

    private val gson = Gson()

    private val api: MonthlyReflectionApi? by lazy {
        val baseUrl = BuildConfig.MONTHLY_REFLECTION_BASE_URL
        if (baseUrl.isBlank() || baseUrl.contains("YOUR_REGION-YOUR_PROJECT")) {
            null
        } else {
            Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(MonthlyReflectionApi::class.java)
        }
    }

    suspend fun requestComment(
        prompt: String,
        payload: MonthlyReflectionPayload
    ): String? {
        val client = api ?: return null

        return try {
            val response = client.generateMonthlyReflection(
                MonthlyReflectionRequest(
                    prompt = prompt,
                    payload = payload
                )
            )
            response.comment.trim().ifBlank { null }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun toJson(payload: MonthlyReflectionPayload): String = gson.toJson(payload)
}
