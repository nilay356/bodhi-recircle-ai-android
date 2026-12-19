package com.example.myapplication.data.remote.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ScanResult(
    val itemName: String,
    val material: String,
    val wasteCategory: String,
    val environmentalImpact: String,
    val decompositionTime: String,
    val recyclingInstructions: String,
    val reuseIdeas: String,
    val carbonSavings: String,
    val ecoScore: Int,
    val materialComposition: Map<String, Int> = emptyMap()
) : Parcelable