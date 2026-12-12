package com.gregorio.atlante.core.data

import com.gregorio.atlante.core.domain.NfcNormalizer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.BetaInteropApi
import platform.Foundation.NSString
import platform.Foundation.create
import platform.Foundation.precomposedStringWithCanonicalMapping

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual fun platformNfcNormalizer(): NfcNormalizer =
    NfcNormalizer { NSString.create(string = it).precomposedStringWithCanonicalMapping }
