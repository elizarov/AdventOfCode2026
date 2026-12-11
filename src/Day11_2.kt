import java.util.TreeMap

fun main() {
    val input = readInput("Day11")
    val start = 2026L
    var cur = TreeMap<Long, LongRange>()
    cur[start] = start..start
    for (s in input.reversed()) {
        val t = s.split(" ")
        val neg = t[3] == "-"
        val shift = if (neg) t[2].toLong() else t[4].toLong()
        val guard = t.size > 5
        val above = guard && t[7] == ">"
        val limit = if (guard) t[8].toLong() else 0L
        val next = TreeMap<Long, LongRange>()
        fun addRange(a0: Long, b0: Long) {
            if (a0 > b0) return
            var a = a0
            var b = b0
            val start = next.floorKey(a - 1)
            val it: MutableIterator<MutableMap.MutableEntry<Long, LongRange>> =
                (if (start == null) next else next.tailMap(start)).entries.iterator()
            while (it.hasNext()) {
                val e: MutableMap.MutableEntry<Long, LongRange> = it.next()
                val r = e.value
                if (r.last < a - 1) continue
                var remove = false
                if (r.first < a) {
                    a = r.first
                    remove = true
                }
                if (r.first > b + 1) break
                if (r.last > b) {
                    b = r.last
                    remove = true
                }
                if (remove) it.remove()
            }
            next[a] = a..b
        }
        for (r in cur.values) {
            val a = r.first
            val b = r.last
            var pa = a - shift
            var pb = b - shift
            if (neg) pa = -pb.also { pb = -pa}
            if (guard) {
                if (above) {
                    addRange(a, minOf(b, limit))
                    addRange(maxOf(pa, limit + 1), pb)
                } else {
                    addRange(maxOf(a, limit), b)
                    addRange(pa, minOf(pb, limit - 1))
                }
            } else {
                addRange(pa, pb)
            }
        }
        cur = next
    }
    var ans = 0L
    for (r in cur.values) {
        ans += r.last - r.first + 1
    }
    println(ans)
}
