package com.deividapps.hailgames

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.deividapps.hailgames.data.HailRepository
import com.deividapps.hailgames.data.SettingsRepository
import com.deividapps.hailgames.data.local.HailDatabase
import com.deividapps.hailgames.data.remote.SupabaseApi

/**
 * DI manual: o grafo e pequeno (1 banco, 1 API, 2 repositorios) e
 * construcao explicita aqui e mais simples de depurar que um framework
 * de DI (playbook docs/08). Nada pesado roda na criacao: banco e rede
 * so sao tocados pelo ViewModel, fora da main thread.
 */
class HailgamesApp : Application(), SingletonImageLoader.Factory {

    val repository: HailRepository by lazy {
        HailRepository(
            dao = HailDatabase.create(this).dao(),
            api = SupabaseApi(),
            seedTextProvider = HailRepository.seedFromAssets(this),
        )
    }

    val settings: SettingsRepository by lazy { SettingsRepository(this) }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory()) }
            .crossfade(true)
            .build()
}
