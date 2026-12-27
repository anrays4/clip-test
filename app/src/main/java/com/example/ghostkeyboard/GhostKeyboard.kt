package com.example.ghostkeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class GhostKeyboard : InputMethodService() {

    override fun onCreateInputView(): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        val button = Button(this).apply {
            text = "Insert Text"
            setOnClickListener {
                currentInputConnection?.commitText("Ronaldo", 1)
            }
        }

        layout.addView(button)
        return layout
    }

    override fun onStartInputView(
        info: EditorInfo?,
        restarting: Boolean
    ) {
        super.onStartInputView(info, restarting)
    }
}
