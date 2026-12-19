package com.example.myapplication.domain

import com.example.myapplication.models.ReCircleModel

/**
 * Placeholder for use cases in ReCircle AI application.
 */
interface ReCircleUseCase {
    suspend fun execute(): ReCircleModel
}