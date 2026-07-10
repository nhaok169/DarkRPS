package com.darkrps.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.darkrps.R
import com.darkrps.core.model.RpsMove

fun RpsMove.displayName(): String = when (this) {
    RpsMove.ROCK -> "石头"
    RpsMove.PAPER -> "布"
    RpsMove.SCISSORS -> "剪刀"
}

@Composable
fun RpsMove.displayNameResource(): String = stringResource(
    when (this) {
        RpsMove.ROCK -> R.string.move_rock
        RpsMove.PAPER -> R.string.move_paper
        RpsMove.SCISSORS -> R.string.move_scissors
    },
)
