package com.gregorio.atlante

import com.gregorio.atlante.core.data.DefaultAppDispatchers
import com.gregorio.atlante.core.data.NoOpAppLogger
import com.gregorio.atlante.core.data.platformDevelopmentLogger
import com.gregorio.atlante.core.data.platformNfcNormalizer
import com.gregorio.atlante.core.domain.AppDispatchers
import com.gregorio.atlante.core.domain.AppEvent
import com.gregorio.atlante.core.domain.AppLogger
import com.gregorio.atlante.core.domain.NfcNormalizer
import com.gregorio.atlante.core.domain.TextValidator
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

internal fun applicationModule(
    isDevelopmentBuild: Boolean,
    dispatchers: AppDispatchers = DefaultAppDispatchers(),
    nfcNormalizer: NfcNormalizer = platformNfcNormalizer(),
    developmentLogger: () -> AppLogger = { platformDevelopmentLogger() }
): Module = module {
    single<AppDispatchers> { dispatchers }
    single<NfcNormalizer> { nfcNormalizer }
    single { TextValidator(get()) }
    single<AppLogger> { if (isDevelopmentBuild) developmentLogger() else NoOpAppLogger }
    viewModelOf(::ScaffoldingViewModel)
    viewModelOf(::NavigationCheckViewModel)
    if (isDevelopmentBuild) {
        viewModelOf(::DesignSystemGalleryViewModel)
    }
}

fun initializeApplication(isDevelopmentBuild: Boolean) {
    val koin = startKoin {
        modules(applicationModule(isDevelopmentBuild))
    }.koin
    koin.get<AppLogger>().log(AppEvent.APP_STARTED)
}

fun recordHostViewCreated() {
    KoinPlatform.getKoin().get<AppLogger>().log(AppEvent.HOST_VIEW_CREATED)
}
