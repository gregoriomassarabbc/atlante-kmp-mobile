package com.gregorio.atlante.core.data

import com.gregorio.atlante.core.domain.NfcNormalizer
import java.text.Normalizer

actual fun platformNfcNormalizer(): NfcNormalizer =
    NfcNormalizer { Normalizer.normalize(it, Normalizer.Form.NFC) }
