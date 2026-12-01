package com.github.avbox.osc.util

import kotlinx.coroutines.flow.StateFlow

// UI 层订阅无字海报缓存版本的入口（实现转发自 TmdbImages.posterEpoch）
val TmdbPosterEpoch: StateFlow<Int>
    get() = TmdbImages.posterEpoch
