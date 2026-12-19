package com.example.myapplication.data

import com.example.myapplication.models.ReCircleModel
import com.example.myapplication.repository.ReCircleRepository

class ReCircleRepositoryImpl : ReCircleRepository {

    override suspend fun getData(): ReCircleModel {
        return ReCircleModel()
    }
}