fun main() {
    val input = readInput("Day11")
    var acc = 2026L
    for (s in input) {
        val t = s.split(" ")
        if (t.size > 5) {
            check(t[5] == "if")
            val cond = when (t[7]) {
                "<" -> acc < t[8].toLong()
                ">" -> acc > t[8].toLong()
                else -> error(s)
            }
            if (!cond) continue
        }
        acc = when (t[3]) {
            "+" -> acc + t[4].toLong()
            "-" -> t[2].toLong() - acc
            else -> error(s)
        }
    }
    println(acc)
}

