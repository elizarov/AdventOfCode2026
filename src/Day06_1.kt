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

    val cs = g.toList().filter { it.second.size == 2 }.map { it.first }
    check(cs.size == 4)
    val ds = cs.map { distFrom(it) }
    for (u in g.keys) {
        val du = ds.map { it[u]!! }
        if (du.distinct().size == 1) {
            println(u)
            return
        }
    }
}