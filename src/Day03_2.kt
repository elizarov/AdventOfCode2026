import kotlin.math.min

fun main() {
    val a = readInput("Day03").toCharArray2()
    val (n, m) = a.size2()
    var cnt = 0
    for (i in 0..<n) for (j in 0..<m) if (a[i][j] == '#') {
        for (p in 1..<min(n - i, m - j)) for (q in 0..<min(i + 1, m - j - p)) {
            if (a[i + p][j + q] == '#' && a[i - q][j + p] == '#' && a[i + p - q][j + q + p] == '#') cnt++
        }
    }
    println(cnt)
}