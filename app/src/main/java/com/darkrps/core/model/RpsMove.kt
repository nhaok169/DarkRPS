package com.darkrps.core.model

enum class RpsMove {
    ROCK,
    PAPER,
    SCISSORS,
    ;

    fun beats(other: RpsMove): Boolean = when (this) {
        ROCK -> other == SCISSORS
        PAPER -> other == ROCK
        SCISSORS -> other == PAPER
    }

    fun counter(): RpsMove = when (this) {
        ROCK -> PAPER
        PAPER -> SCISSORS
        SCISSORS -> ROCK
    }
}
