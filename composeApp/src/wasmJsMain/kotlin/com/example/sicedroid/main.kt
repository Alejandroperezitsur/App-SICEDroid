package com.example.sicedroid

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.example.sicedroid.db.WebLocalDataSource
import kotlinx.browser.document

private fun requestedDemo(): Boolean = js("new URLSearchParams(window.location.search).get('demo') === '1'")

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(document.body!!) {
        App(localDataSource = WebLocalDataSource(), allowDemo = true, startInDemo = requestedDemo())
    }
}
