package com.alexrdclement.mediaplayground.data.disk.di

import com.alexrdclement.mediaplayground.data.disk.PathProvider
import com.alexrdclement.mediaplayground.data.disk.PathProviderImpl
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import com.alexrdclement.mediaplayground.media.store.PathProvider as MediaStorePathProvider

@BindingContainer
interface PathProviderModule {
    @Binds
    val PathProviderImpl.bind: PathProvider

    @Binds
    val PathProviderImpl.bindMediaStore: MediaStorePathProvider
}
