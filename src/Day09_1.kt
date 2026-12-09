fun main() {
    val a = readInput("Day09").map { it.toCharArray() }.toTypedArray()
    val U = 1
    val D = 2
    val L = 4
    val R = 8
    val cost = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )
    val tr = mapOf(
        'F' to D + R,
        '7' to D + L,
        'L' to U + R,
        'J' to U + L,
        '-' to L + R,
        '|' to U + D
    )
    val bk = tr.toList().associateBy({ it.second }, { it.first })
    val dirs = mapOf(
        U to P2(-1, 0),
        D to P2(1, 0),
        L to P2(0, -1),
        R to P2(0, 1)
    )
    val neg = mapOf(
        U to D,
        D to U,
        L to R,
        R to L
    )
    val (n, m) = a.size2()
    fun getPot(i: Int, j: Int, d: Int): Boolean =
        i in 0..<n && j in 0..<m && when (a[i][j]) {
            '#' -> false
            '.' -> true
            else -> (tr[a[i][j]]!! and d) != 0
        }
    fun getReal(i: Int, j: Int, d: Int): Boolean =
        i in 0..<n && j in 0..<m && when (a[i][j]) {
            '#', '.' -> false
            else -> (tr[a[i][j]]!! and d) != 0
        }
    do {
        var changes = false
        for (i in 0..<n) for (j in 0..<m) if (a[i][j] == '.') {
            var sPot = 0
            var sReal = 0
            for ((d0, p) in dirs) {
                if (getPot(i + p.i, j + p.j, neg[d0]!!)) {
                    sPot += d0
                }
                if (getReal(i + p.i, j + p.j, neg[d0]!!)) {
                    sReal += d0
                }
            }
            val c = bk[sPot] ?: bk[sReal]
            if (c != null) {
                a[i][j] = c
                changes = true
            }
        }
    } while (changes)
    var ans = 0L
    for (i in 0..<n) {
        println(a[i].concatToString())
        for (j in 0..<m) {
            val c = cost[a[i][j]]
            if (c != null) ans += (1 + i + j * 1000L) * c
        }
    }
    println(ans)

}