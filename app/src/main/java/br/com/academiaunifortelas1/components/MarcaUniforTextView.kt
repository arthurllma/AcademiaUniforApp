package br.com.academiaunifortelas1.components

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class MarcaUniforTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    init {
        aplicarEstiloMarca(text)
    }

    override fun setText(text: CharSequence?, type: BufferType?) {
        val textFormatado = formatarTextoMarca(text)
        super.setText(textFormatado, type)
    }

    private fun aplicarEstiloMarca(charSequence: CharSequence?) {
        if (!charSequence.isNullOrEmpty()) {
            val textFormatado = formatarTextoMarca(charSequence)
            if (textFormatado !== charSequence) {
                super.setText(textFormatado, BufferType.SPANNABLE)
            }
        }
    }

    private fun formatarTextoMarca(rawText: CharSequence?): CharSequence {
        if (rawText.isNullOrEmpty()) return ""
        val strText = rawText.toString()
        val indexUnifor = strText.indexOf("Unifor", ignoreCase = true)
        if (indexUnifor != -1) {
            val spannable = SpannableString(strText)
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                indexUnifor,
                indexUnifor + "Unifor".length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            return spannable
        }
        return rawText
    }
}
