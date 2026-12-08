package br.com.devmobileaj.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale

object FormatterCurrency {
    fun formatCurrency( valor : Double ): String {
       val format = DecimalFormat("0.00")
       return format.format( valor )
    }

}