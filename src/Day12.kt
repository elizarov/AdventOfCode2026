import java.util.PriorityQueue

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

    val maxDepth = 9
    println("$n x $m, depth = $maxDepth")

    val (di, dj) = RDLU_DIRS

    val R = 0
    val D = 1
    val L = 2
    val U = 3

    fun dirPos(d: Int): P2 {
        return when (d) {
            R -> P2(n / 2, m - 1)
            D -> P2(n - 1, m / 2)
            L -> P2(n / 2, 0)
            U -> P2(0, m / 2)
            else -> error("!")
        }
    }

    data class Pos(val i: Int, val j: Int, val dir: Int) {
        var dist: Long = 0
    }

    val dp = Array(maxDepth + 1) { HashMap<Char, LongArray>() }
    fun ansIndex(sDir: Int, eDir: Int): Int = sDir * 4 + eDir
    val inf0 = Int.MAX_VALUE / 4
    val inf = Long.MAX_VALUE / 4
    fun dist2Long(d: Int): Long {
        check(d >= 0)
        return if (d < inf0) d.toLong() else inf
    }

    fun solve(depth: Int, name: Char, sDir: Int, eDir: Int): Long {
        val dpa = dp[depth][name] ?: LongArray(16) { -1 }.also {
            dp[depth][name] = it
        }
        if (dpa[ansIndex(sDir, eDir)] >= 0) return dpa[ansIndex(sDir, eDir)]
        if (depth == 0) {
            val a = rs[name]!!.mun
            val (i0, j0) = dirPos(sDir)
            check(a[i0][j0] == '.')
            val dd = mazeDistances(n, m, i0, j0, inf0) { i, j, _ -> a[i][j] == '.' }
            for (d1 in 0..3) {
                val (i1, j1) = dirPos(d1)
                dpa[ansIndex(sDir, d1)] = dist2Long(dd[i1][j1])
            }
        } else {
            val visited = HashSet<Pos>()
            val pq = PriorityQueue<Pos> { a, b -> a.dist.compareTo(b.dist) }
            val dm = HashMap<Pos, Pos>()
            fun enq(i: Int, j: Int, dir: Int, dist: Long) {
                check(dist >= 0)
                if (dist >= inf) return
                val p = Pos(i, j, dir)
                if (p in visited) return
                val cur = dm[p]
                if (cur != null && cur.dist <= dist) return
                p.dist = dist
                dm[p] = p
                pq += p
            }

            val (sI, sJ) = dirPos(sDir)
            enq(sI, sJ, sDir, 0)

            val a = rs[name]!!.rec
            while (pq.isNotEmpty()) {
                val p = pq.poll()!!
                if (!visited.add(p)) continue
                val (i, j, dir) = p
                for (d1 in 0..3) {
                    val len = solve(depth - 1, a[i][j], dir, d1)
                    enq(i, j, d1, p.dist + len)
                    val i1 = i + di[d1]
                    val j1 = j + dj[d1]
                    if (i1 in 0..<n && j1 in 0..<m) {
                        val d2 = (d1 + 2) % 4
                        enq(i1, j1, d2, p.dist + len + 1)
                    }
                }
            }
            for (d1 in 0..3) {
                val (i1, j1) = dirPos(d1)
                val p1 = Pos(i1, j1, d1)
                val dist = dm[p1]?.dist ?: inf
                dpa[ansIndex(sDir, d1)] = dist
            }
        }
        check(dpa[ansIndex(sDir, eDir)] >= 0)
        return dpa[ansIndex(sDir, eDir)]
    }
    println(solve(maxDepth, 'T', L, R))
}