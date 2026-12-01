package com.github.avbox.osc.bean

interface TmdbPosterCache {
    fun tmdbCachedRating(name: String?, year: Int, altName: String?): Double? = null

    fun tmdbCachedPoster(name: String?, year: Int, altName: String?): String?

    fun tmdbCachedLogo(name: String?, year: Int, altName: String?): String? = null

    suspend fun tmdbResolveLogo(name: String?, year: Int, altName: String?): String = ""

    fun tmdbCachedRankedPoster(name: String?, year: Int, altName: String?): String? = null

    suspend fun tmdbResolveRankedPoster(name: String?, year: Int, altName: String?): String = ""
}
