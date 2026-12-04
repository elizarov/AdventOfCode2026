fun main() {
    val s = readInput("Day04").joinToString("")
    val n = s.length
    var x = 1
    while (x < n) {
        val t = s.toCharArray()
        var ok = true
        for (i in 0..<n) {
            val j = i % x
            if (t[i] != t[j]) {
                when {
                    t[i] == '?' -> continue
                    t[j] == '?' -> {
                        t[j] = t[i]
                        continue
                    }
                    else -> {
                        ok = false
                        break
                    }
                }
            }
        }
        if (ok) break
        x++
    }
    println(x)
}