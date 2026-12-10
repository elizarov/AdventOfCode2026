fun main() {
    val inputs = readInput("Day10").parts { it.toCharArray2() }
    var ans = 1L
    for (a in inputs) {
        val (n, m) = a.size2()
        val rs = a.toListOfP2If { it == '@' }
        val ss = a.toListOfP2If { it == 'S' }
        var sum = 0
        val u = BooleanArray(ss.size)
        for ((i0, j0) in rs) {
            val d = mazeDistances(n, m, i0, j0) { i, j, _ -> a[i][j] == '.' || a[i][j] == 'S' }
            var bestD = Int.MAX_VALUE
            var bestK = -1
            for (k in 0..<ss.size) if (!u[k] && d[ss[k].i][ss[k].j] < bestD) {
                bestD = d[ss[k].i][ss[k].j]
                bestK = k
            }
            u[bestK] = true
            sum += bestD
        }
        println("Robots: ${rs.size}; Shelters: ${ss.size}; Dist: $sum")
        ans *= sum
    }
    println(ans)
}