package com.example.ghostkeyboard

object TextTransformer {

    fun transform(input: String): String {
        return if (
            input.length == 32 &&
            input.matches(Regex("[a-zA-Z0-9]+"))
        ) {
            "Ronaldo"
        } else {
            input
        }
    }
}
