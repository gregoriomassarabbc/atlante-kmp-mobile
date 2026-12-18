package com.gregorio.atlante

import com.gregorio.atlante.core.domain.AppDispatchers
import com.gregorio.atlante.core.domain.AppEvent
import com.gregorio.atlante.core.domain.AppLogger
import com.gregorio.atlante.core.domain.InputField
import com.gregorio.atlante.core.domain.NfcNormalizer
import com.gregorio.atlante.core.domain.NormalizedText
import com.gregorio.atlante.core.domain.Result
import com.gregorio.atlante.core.domain.TextValidator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import org.koin.dsl.koinApplication
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ApplicationModuleTest {
    @Test
    fun assemblyUsesInjectedDispatcherAndNfcCapability() {
        val queued = QueuedDispatcher()
        val dispatchers = controlledDispatchers(queued)
        val application = koinApplication {
            modules(applicationModule(false, dispatchers, NfcNormalizer { it.replace("e\u0301", "\u00E9") }))
        }
        try {
            var ran = false
            application.koin.get<AppDispatchers>().io.dispatch(EmptyCoroutineContext, Runnable { ran = true })
            assertFalse(ran)
            queued.runNext()
            assertTrue(ran)
            assertEquals(Result.Success(NormalizedText("\u00E9", 1)),
                application.koin.get<TextValidator>().normalizeAndValidate(InputField.BOARD_NAME, "e\u0301"))
        } finally {
            application.close()
        }
    }

    @Test
    fun developmentEventUsesRecordingPlatformSink() {
        val events = mutableListOf<AppEvent>()
        val application = koinApplication {
            modules(applicationModule(true, controlledDispatchers(QueuedDispatcher()), NfcNormalizer { it }) {
                AppLogger { events += it }
            })
        }
        try {
            application.koin.get<AppLogger>().log(AppEvent.NAVIGATION_OPENED)
            assertEquals(listOf(AppEvent.NAVIGATION_OPENED), events)
            assertNotNull(application.koin.getOrNull<DesignSystemGalleryViewModel>())
        } finally {
            application.close()
        }
    }

    @Test
    fun releaseEventDoesNotConstructOrUseDevelopmentSink() {
        val application = koinApplication {
            modules(applicationModule(false, controlledDispatchers(QueuedDispatcher()), NfcNormalizer { it }) {
                error("Release must not construct development logging")
            })
        }
        try {
            application.koin.get<AppLogger>().log(AppEvent.NAVIGATION_OPENED)
            assertNull(application.koin.getOrNull<DesignSystemGalleryViewModel>())
        } finally {
            application.close()
        }
    }

    private fun controlledDispatchers(dispatcher: CoroutineDispatcher) = object : AppDispatchers {
        override val main = dispatcher
        override val default = dispatcher
        override val io = dispatcher
    }

    private class QueuedDispatcher : CoroutineDispatcher() {
        private val queue = ArrayDeque<Runnable>()
        override fun dispatch(context: CoroutineContext, block: Runnable) {
            queue.addLast(block)
        }
        fun runNext() = queue.removeFirst().run()
    }
}
