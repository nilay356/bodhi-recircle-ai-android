package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Entity(tableName = "scan_history")
@Parcelize
data class ScanHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val itemName: String,
    val material: String,
    val wasteCategory: String,
    val environmentalImpact: String,
    val decompositionTime: String,
    val recyclingInstructions: String,
    val reuseIdeas: String,
    val carbonSavings: String,
    val ecoScore: Int,
    val materialComposition: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val imageUri: String = "",
    val isFavorite: Boolean = false  // ← NEW
) : Parcelable