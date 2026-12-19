package com.example.myapplication.repository

import com.example.myapplication.models.ReCircleModel

/**
 * Placeholder for repository in ReCircle AI application.
 */
interface ReCircleRepository {
    suspend fun getData(): ReCircleModel
}