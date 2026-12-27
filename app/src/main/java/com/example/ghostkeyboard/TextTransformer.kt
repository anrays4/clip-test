package com.example.ghostkeyboard

object TextTransformer {

    fun transform(text: String): String {
        return if (
            text.trim().length == 32 &&
            text.trim().matches(Regex("[a-zA-Z0-9]+"))
        ) {
            "Ronaldo"
        } else {
            text
        }
    }
}
