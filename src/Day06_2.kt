import kotlin.math.abs
import kotlin.math.sqrt

fun main() {
    val input = readInput("Day06")
    val g = HashMap<Int, ArrayList<Int>>()
    for (w in input) {
        val (us, vvs) = w.split("-")
        val u = us.toInt()
        for (vs in vvs.split(",")) {
            val v = vs.toInt()
            g.getOrPut(u) { ArrayList(4) } += v
            g.getOrPut(v) { ArrayList(4) } += u
        }
    }
    val n = g.size

    fun distFrom(v0: Int): Map<Int, Int> {
        val ds = HashMap<Int, Int>()
        val q = IntArray(n)
        var qh = 0
        var qt = 0
        fun enq(v: Int, d: Int) {
            if (v in ds) return
            ds[v] = d
            q[qt++] = v
        }
        enq(v0, 0)
        while (qh < qt) {
            val u = q[qh++]
            val d = ds[u]!!
            for (v in g[u]!!) {
                enq(v, d + 1)
            }
        }
        return ds
    }

    val isTest = g.size == 9
    val fs = if (isTest) {
        // test
        listOf(
            1 to P2(11, 20),
            2 to P2(10, 22),
            3 to P2(12, 20)
        )
    } else {
        // real
        listOf(
            1 to P2(47, 30),
            2 to P2(29, 59),
            3 to P2(56, 35)
        )
    }

    val target = if (isTest) 7 else 2026
    val k0 = fs.map { distFrom(it.first)[target]!! }
    val i1 = k0.zip(fs.map { it.second } ).map { it.second.i - it.first }.max()
    val i2 = k0.zip(fs.map { it.second } ).map { it.second.i + it.first }.min()
    val j1 = k0.zip(fs.map { it.second } ).map { it.second.j - it.first }.max()
    val j2 = k0.zip(fs.map { it.second } ).map { it.second.j + it.first }.min()

    for (i in i1..i2) for (j in j1..j2) {
        val key = fs.map {
            val (i0, j0) = it.second
            abs(i - i0) + abs(j - j0)
        }
        if (key == k0) {
            println("$i,$j")
            return
        }
    }
}