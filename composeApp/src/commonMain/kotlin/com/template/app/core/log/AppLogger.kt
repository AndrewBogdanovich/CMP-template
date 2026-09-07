package com.template.app.core.log

import co.touchlab.kermit.Logger

object AppLogger {
    private val logger = Logger.withTag("TemplateApp")

    fun d(message: String) = logger.d { message }
    fun i(message: String) = logger.i { message }
    fun e(message: String, throwable: Throwable? = null) = logger.e(throwable) { message }
}
