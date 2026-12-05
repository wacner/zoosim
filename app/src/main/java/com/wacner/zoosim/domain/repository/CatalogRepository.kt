package com.wacner.zoosim.domain.repository

import com.wacner.zoosim.domain.model.Disease
import com.wacner.zoosim.domain.model.Drug
import com.wacner.zoosim.domain.model.Feed

interface CatalogRepository {
    suspend fun getDiseases(): List<Disease>
    suspend fun getDiseaseById(id: Long): Disease?
    suspend fun getDrugs(): List<Drug>
    suspend fun getDrugById(id: Long): Drug?
    suspend fun getFeeds(): List<Feed>
    suspend fun getFeedByName(name: String): Feed?
    suspend fun seedIfEmpty()
}
