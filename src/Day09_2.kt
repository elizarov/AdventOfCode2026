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
    fun allPot(i: Int, j: Int): Int {
        var sum = 0
        for ((d0, p) in dirs) if (getPot(i + p.i, j + p.j, neg[d0]!!)) {
            sum += d0
        }
        return sum
    }
    fun allReal(i: Int, j: Int): Int {
        var sum = 0
        for ((d0, p) in dirs) if (getReal(i + p.i, j + p.j, neg[d0]!!)) {
            sum += d0
        }
        return sum
    }
    fun hasConflict(i: Int, j: Int): Boolean {
        for ((di, dj) in dirs.values) if (allReal(i + di, j + dj).countOneBits() > 2) return true
        return false
    }

    fun rollback(sv: List<P2>) {
        for ((i, j) in sv) a[i][j] = '.'
    }

    fun update(ps: List<P2>): List<P2>? {
        val upd = ArrayList<P2>()
        do {
            var changes = false
            for ((i, j) in ps) if (a[i][j] == '.') {
                val c = bk[allPot(i, j)] ?: bk[allReal(i, j)]
                if (c != null) {
                    a[i][j] = c
                    upd += P2(i, j)
                    if (hasConflict(i, j)) {
                        rollback(upd)
                        return null
                    }
                    changes = true
                }
            }
        } while (changes)
        return upd
    }
    val ps = ArrayList<P2>()
    for (i in 0..<n) for (j in 0..<m) if (a[i][j] == '.') ps += P2(i, j)
    check(update(ps) != null)

    fun answer(): Long {
        var ans = 0L
        for (i in 0..<n) {
            print(i.toString().padStart(3, ' '))
            print(": ")
            println(a[i].concatToString())
            for (j in 0..<m) {
                val c = cost[a[i][j]]
                if (c != null) ans += (1 + i + j * 1000L) * c
            }
        }
        println("===")
        println()
        return ans
    }

    answer()

    val u = Array(n) { BooleanArray(m) }
    fun scan(i: Int, j: Int) {
        if (i !in 0..<n || j !in 0..<m) return
        if (a[i][j] != '.' || u[i][j]) return
        u[i][j] = true
        ps += P2(i, j)
        for ((di, dj) in dirs.values) scan(i + di, j + dj)
    }
    fun rescan(i: Int, j: Int) {
        ps.clear()
        scan(i, j)
        for ((i1, j1) in ps) u[i1][j1] = false
    }

    var expected = n * m
    for (i in 0..<n) for (j in 0..<m) if (a[i][j] == '#') expected--

    fun isCandidatePsValid(): Boolean {
        val v = HashSet<P2>()
        for (p in ps) if (p !in v) {
            var i = p.i
            var j = p.j
            var d = tr[a[i][j]]!!.takeLowestOneBit()
            var cnt = 1
            while (cnt < expected) {
                val (di, dj) = dirs[d]!!
                i += di
                j += dj
                if (i == p.i && j == p.j) return false
                if (a[i][j] == '.') break
                v += P2(i, j)
                d = tr[a[i][j]]!! and neg[d]!!.inv()
                cnt++
            }
        }
        return true
    }

    var singleCandidate: Map<P2, Char>? = null

    fun findAllInPs(k0: Int): Boolean {
        var k = k0
        while (k < ps.size && a[ps[k].i][ps[k].j] != '.') k++
        if (k >= ps.size) {
            if (isCandidatePsValid()) {
                if (singleCandidate != null) return false
                val candidate = HashMap<P2, Char>()
                for (p in ps) candidate[p] = a[p.i][p.j]
                singleCandidate = candidate
            }
            return true
        }
        val (i, j) = ps[k]
        val sPot = allPot(i, j)
        var single = true
        for ((c, d) in tr) if ((d and sPot) == d) {
            a[i][j] = c
            if (hasConflict(i, j)) continue
            val sv = update(ps) ?: continue
            single = findAllInPs(k + 1)
            for ((i1, j1) in sv) a[i1][j1] = '.'
            if (!single) break
        }
        a[i][j] = '.'
        return single
    }

    var remainingToScan: Int
    do {
        remainingToScan = 0
        var changes = false
        for (i0 in 0..<n) for (j0 in 0..<m) if (a[i0][j0] == '.' && !u[i0][j0]) {
            ps.clear()
            scan(i0, j0)
            singleCandidate = null
            val single = findAllInPs(0)
            val candidate = singleCandidate!!
            if (single) {
                for ((p, c) in candidate) a[p.i][p.j] = c
                changes = true
                continue
            }
            remainingToScan++
        }
        for (i in 0..<n) u[i].fill(false)
    } while (changes)

    answer()
    println("=== REMAINING TO SCAN AREAS: $remainingToScan")

    // THIS IS TOTALLY OPTIONAL: THE ANSWER IS ALWAYS FOUND IN THE FIRST PHASE
    fun find(i0: Int, j0: Int, d00: Int, cnt0: Int): Boolean {
        var i = i0
        var j = j0
        var d0 = d00
        var cnt = cnt0
        while (a[i][j] != '.') {
            val d1 = tr[a[i][j]]!! and d0.inv()
            val (di, dj) = dirs[d1]!!
            cnt++
            if (i == 0 && j == 0) return cnt == expected
            i += di
            j += dj
            d0 = neg[d1]!!
        }
        check(a[i][j] == '.')
        rescan(i, j)
        val sPot = allPot(i, j)
        for ((c, d) in tr) if ((d and sPot) == d) {
            val d1 = d and d0.inv()
            val (di, dj) = dirs[d1] ?: continue
            a[i][j] = c
            if (hasConflict(i, j)) continue
            val sv = update(ps) ?: continue
            if (find(i + di, j + dj, neg[d1]!!, cnt + 1)) return true
            rollback(sv)
        }
        a[i][j] = '.'
        return false
    }
    if (!find(0, 1, L, 0)) {
        println("!!! NOT FOUND !!!")
    }

    println(answer())
}