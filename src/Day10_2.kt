import java.util.PriorityQueue

fun main() {
    val inputs = readInput("Day10").parts { it.toCharArray2() }
    var ans = 1L
    val (dis, djs) = RDLU_DIRS
    for (a in inputs) {
        val (n, m) = a.size2()
        val rs = a.toListOfP2If { it == '@' }
        val ss = a.toListOfP2If { it == 'S' }
        val rn = rs.size
        check(ss.size == rn)

        val inf = Int.MAX_VALUE / 2
        val ds = Array(n) { IntArray(m) { inf } }
        for ((i0, j0) in ss) {
            val dsk = mazeDistances(n, m, i0, j0, inf) { i, j, _ -> a[i][j] == '.' || a[i][j] == '@' }
            for (i in 0..<n) for (j in 0..<m) if (dsk[i][j] < inf) {
                check(ds[i][j] == inf)
                ds[i][j] = dsk[i][j]
            }
        }

        data class St(val i: IntArray, val j: IntArray, var de: Int) {
            override fun equals(other: Any?): Boolean =
                other is St && i.contentEquals(other.i) && j.contentEquals(other.j)
            override fun hashCode(): Int = 239 * i.contentHashCode() + j.contentHashCode()
            fun copy(de: Int = this.de) = St(i.clone(), j.clone(), de)
        }

        fun St(): St = St(IntArray(rn), IntArray(rn), 0)

        fun estDist(st: St): Int {
            var sum = 0
            for (k in 0..<rn) {
                sum += ds[st.i[k]][st.j[k]]
                check(sum < inf)
            }
            return (sum + rn - 1) / rn
        }

        val dm = HashMap<St, Int>()
        val pq = PriorityQueue<St> { a, b -> a.de.compareTo(b.de) }

        var dist = Int.MAX_VALUE
        fun enq(st0: St, d: Int) {
            val old = dm[st0]
            if (old != null && old <= d) return
            val st = st0.copy(de = d + estDist(st0))
            dm[st] = d
            pq.offer(st)
            for (k in 0..<rn) if (a[st.i[k]][st.j[k]] != 'S') return
            dist = d
        }

        val start = St()
        for (k in 0..<rn) {
            start.i[k] = rs[k].i
            start.j[k] = rs[k].j
            a[rs[k].i][rs[k].j] = '.'
        }
        enq(start, 0)
        val s1 = St()
        val visited = HashSet<St>()
        while (dist == Int.MAX_VALUE) {
            val s0 = pq.poll()!!
            if (!visited.add(s0)) continue
            val d0 = dm[s0]!!
            for (dir in 0..3) {
                val di = dis[dir]
                val dj = djs[dir]
                for (k in 0..<rn) {
                    val i1 = s0.i[k] + di
                    val j1 = s0.j[k] + dj
                    if (i1 in 0..<n && j1 in 0..<m && (a[i1][j1] == '.' || a[i1][j1] == 'S')) {
                        s1.i[k] = i1
                        s1.j[k] = j1
                    } else {
                        s1.i[k] = s0.i[k]
                        s1.j[k] = s0.j[k]
                    }
                }
                enq(s1, d0 + 1)
            }
        }
        println("Robots: ${rs.size}; Dist: $dist")
        ans *= dist
    }
    println(ans)
}