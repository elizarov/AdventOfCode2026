import kotlin.math.abs

fun r(n: Int, d: Int = 1): Rat {
    if (d == 1) return when (n) {
        0 -> Rat.ZERO
        1 -> Rat.ONE
        else -> Rat(n, d)
    }
    var g = gcd(abs(n), abs(d))
    if (d < 0) g = -g
    return Rat(n / g, d / g)
}

fun r(n: Long, d: Long = 1L): Rat {
    if (d == 1L) return when (n) {
        0L -> Rat.ZERO
        1L -> Rat.ONE
        else -> Rat(n.toInt(), 1)
    }
    var g = gcd(abs(n), abs(d))
    if (d < 0) g = -g
    return Rat((n / g).toInt(), (d / g).toInt())
}

data class Rat(val n: Int, val d: Int) {
    override fun toString(): String = if (d == 1) "$n" else "$n/$d"
    fun isZero() = n == 0 && d == 1
    fun isOne() = n == 1 && d == 1
    fun isMinusOne() = n == -1 && d == 1
    operator fun plus(that: Rat): Rat {
        val g = lcm(d, that.d)
        return r(n * (g / d) + that.n * (g / that.d), g)
    }
    operator fun minus(that: Rat): Rat {
        val g = lcm(d, that.d)
        return r(n * (g / d) - that.n * (g / that.d), g)
    }
    operator fun times(that: Rat): Rat {
        val n = n.toLong() * that.n
        val d = d.toLong() * that.d
        return r(n, d)
    }
    operator fun div(that: Rat): Rat {
        check(!that.isZero())
        val n = n.toLong() * that.d
        val d = d.toLong() * that.n
        return r(n, d)
    }
    operator fun unaryMinus(): Rat = Rat(-n, d)
    companion object {
        val ZERO = Rat(0, 1)
        val ONE = Rat(1, 1)
    }
}

private tailrec fun gcd(x: Int, y: Int): Int = if (x == 0) y else gcd(y % x, x)
private tailrec fun gcd(x: Long, y: Long): Long = if (x == 0L) y else gcd(y % x, x)
fun lcm(x: Int, y: Int) = (x.toLong() * y / gcd(x, y)).toInt()
