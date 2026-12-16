package com.example.greentime.views.components

import android.graphics.Color
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.rive.Result
import app.rive.Rive
import app.rive.RiveFileSource
import app.rive.rememberRiveFile
import app.rive.rememberRiveWorker

@Composable
fun RiveAnimation(
    @RawRes resId: Int,
    modifier: Modifier = Modifier
) {
    val worker = rememberRiveWorker()
    val fileResult = rememberRiveFile(
        source = RiveFileSource.RawRes.from(resId),
        riveWorker = worker
    )

    if (fileResult is Result.Success) {
        Rive(
            file = fileResult.value,
            modifier = modifier,
            backgroundColor = Color.TRANSPARENT
        )
    }
}
