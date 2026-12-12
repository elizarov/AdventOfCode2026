// Direct and slow implementation to validate input assumption
fun main() {
    val input = readInput("Day12").parts { it }
    class Room(val rec: CharArray2, val mun: CharArray2)
    val rs = HashMap<Char, Room>()
    for (i in 0..<input.size step 3) {
        val prefix = "Room \""
        check(input[i][0].startsWith(prefix))
        val name = input[i][0][prefix.length]
        rs[name] = Room(
            rec = input[i + 1].toCharArray2(),
            mun = input[i + 2].toCharArray2()
        )
    }
    val (n, m) = rs.values.first().mun.size2()
    check(rs.values.all {
        it.mun.size2() == P2(n, m) && it.rec.size2() == P2(n, m)
    })

    fun expand(name: Char, depth: Int): CharArray2 {
        if (depth == 0) return rs[name]!!.mun
        var n1 = n
        var m1 = m
        repeat(depth) {
            n1 *= n
            m1 *= m
        }
        val a = Array(n1) { CharArray(m1) }
        val t = rs[name]!!.rec
        for (i in 0..<n) for (j in 0..<m) {
            val b = expand(t[i][j], depth - 1)
            val (n2, m2) = b.size2()
            for (i2 in 0..<n2) for (j2 in 0..<m2) {
                a[n2 * i + i2][m2 * j + j2] = b[i2][j2]
            }
        }
        return a
    }
    val maxDepth = 4
    val a = expand('T', maxDepth)
    val (n1, m1) = a.size2()
    println("$n x $m, depth = $maxDepth; -> $n1 x $m1")

    println("=== Left->Right ===")
    for (i in 0..<n1) if (a[i][0] == '.'){
        check(a[i][m1 - 1] == '.')
        val inf = Int.MAX_VALUE / 2
        val d = mazeDistances(n1, m1, i, 0, inf) { i, j, _ -> a[i][j] == '.' }
        for (i2 in 0..<n1) if (a[i2][m1 - 1] == '.') {
            val dd = d[i2][m1 - 1]
            if (dd < inf) {
                println("($i,0) -> ($i2,${m1-1}) : $dd")
            }
        }
    }
    println("=== Left->Down ===")
    for (i in 0..<n1) if (a[i][0] == '.'){
        check(a[i][m1 - 1] == '.')
        val inf = Int.MAX_VALUE / 2
        val d = mazeDistances(n1, m1, i, 0, inf) { i, j, _ -> a[i][j] == '.' }
        for (j2 in 0..<m1) if (a[n1 - 1][j2] == '.') {
            val dd = d[n1 - 1][j2]
            if (dd < inf) {
                println("$($i,0) -> (${n1 - 1},$j2) : $dd")
            }
        }
    }


}