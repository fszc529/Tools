package cn.zhangchao.tools.ui.NumberToChinese

object NumberToChinese {
    // 定义数字对应的汉字
    private val DIGITS = arrayOf("零", "壹", "贰", "叁", "肆", "伍", "陆", "柒", "捌", "玖")
    private val UNITS = arrayOf("", "拾", "佰", "仟")
    private val BIG_UNITS = arrayOf("", "万", "亿", "兆")

    fun convert(number: Double): String {
        if (number == 0.0) {
            return ""
        }

        // 处理负数
        if (number < 0) {
            return "负" + convert(-number)
        }

        val numStr = number.toString()

        // 分割整数部分和小数部分
        val (integerPart, decimalPart) = if ('.' in numStr) {
            val parts = numStr.split('.')
            parts[0] to parts[1]
        } else {
            numStr to ""
        }

        // 转换整数部分
        val result = StringBuilder()
        if (integerPart != "0") {
            result.append(convertIntegerPart(integerPart))
        }

        // 转换小数部分
        if (decimalPart.isNotEmpty() && decimalPart.any { it != '0' }) {
            if (result.isEmpty()) {
                result.append(DIGITS[0])
            }
            result.append("点")
            result.append(convertDecimalPart(decimalPart))
        }

        return result.toString()
    }

    private fun convertIntegerPart(integerPart: String): String {
        val sb = StringBuilder()
        val length = integerPart.length

        // 四位一组处理
        for (i in 0 until (length + 3) / 4) {
            val start = maxOf(0, length - (i + 1) * 4)
            val end = length - i * 4
            val group = integerPart.substring(start, end)

            val groupStr = convertFourDigits(group)
            if (groupStr.isNotEmpty()) {
                sb.insert(0, groupStr + BIG_UNITS[i])
            }
        }

        return sb.toString()
    }

    private fun convertFourDigits(fourDigits: String): String {
        val sb = StringBuilder()
        val length = fourDigits.length
        var hasNonZero = false
        var lastWasZero = false

        for (i in 0 until length) {
            val digit = fourDigits[i] - '0'
            if (digit == 0) {
                if (!lastWasZero && hasNonZero && i != length - 1) {
                    sb.append(DIGITS[0])
                    lastWasZero = true
                }
            } else {
                sb.append(DIGITS[digit])
                if (i != length - 1) {
                    sb.append(UNITS[length - 1 - i])
                }
                hasNonZero = true
                lastWasZero = false
            }
        }

        return sb.toString()
    }

    private fun convertDecimalPart(decimalPart: String): String {
        return decimalPart.map { DIGITS[it - '0'] }.joinToString("")
    }
}