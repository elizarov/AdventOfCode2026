import kotlin.math.min

fun main() {
    val a = readInput("Day03").toCharArray2()
    val (n, m) = a.size2()
    var cnt = 0
    for (i in 0..<n) for (j in 0..<m) if (a[i][j] == '#') {
        for (k in 1..<min(n - i, m - j)) {
            val i1 = i + k
            val j1 = j + k
            if (a[i][j1] == '#' && a[i1][j] == '#' && a[i1][j1] == '#') cnt++
        }
    }
    println(cnt)
}