package com.mtfuji.sakura.core.ui

import com.mtfuji.sakura.domain.common.DataError

fun DataError.toUiText(): UiText = UiText.StringResource(
    when (this) {
        DataError.Network.NO_INTERNET -> R.string.core_ui_error_no_internet
        DataError.Network.REQUEST_TIMEOUT -> R.string.core_ui_error_request_timeout
        DataError.Network.TOO_MANY_REQUESTS -> R.string.core_ui_error_too_many_requests
        DataError.Network.SERVER_ERROR -> R.string.core_ui_error_server
        DataError.Network.NOT_FOUND,
        DataError.Network.SERIALIZATION,
        DataError.Network.UNKNOWN -> R.string.core_ui_error_unknown
    },
)
