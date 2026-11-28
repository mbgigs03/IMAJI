package com.learn.imajireborn.utils

import com.learn.imajireborn.connect.StepResponse
import com.learn.imajireborn.connect.SupabaseApi

class StepRepository(private val api: SupabaseApi) {
    suspend fun getSteps(templateName: String): List<StepResponse> {
        return api.getStepsByTemplate(templateName)
    }
}
