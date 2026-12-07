// Exploit particular input regularity to avoid gaussian elimination
fun main() {
    val ls = read07Input()
    val target = if (ls.size > 8) /*real*/ "X" else /*test*/ "SHOVEL"

    val eqs = HashSet<Eq>()

    for (l in ls) {
        when (l) {
            is Fix -> eqs += Eq(listOf(Part(l.name)), r(-l.x),  r(-l.y))
            is Ofs -> eqs += Eq(listOf(Part(l.name, r(-1)), Part(l.base)), r(l.x), r(l.y))
            is Mid -> eqs += Eq(listOf(Part(l.name, r(-2)), Part(l.na), Part(l.nb)))
        }
    }

    var cur = Eq(listOf(Part(target)))

    while (cur.f.isNotEmpty()) {
        // find a variable that's present in a single equation
        val byName = eqs.flatMap { eq -> eq.f.map { part -> eq to part } }
            .groupBy { (_, part) -> part.base }
        val (eq, pivot) = byName.values.firstNotNullOfOrNull { it.singleOrNull() }
            ?: error("CANDIDATE NOT FOUND")
        // drop this equation
        eqs -= eq
        // substitute to cur if needed
        val m = cur.f.associateByTo(HashMap()) { it.base }
        val p0 = m.remove(pivot.base) ?: continue // or just continue if it is not there
        val def = buildDef(pivot, eq)
        for (p1 in def.f) {
            val prev = m.getOrDefault(p1.base, Part(p1.base, Rat.ZERO))
            val mul = prev.mul + p1.mul * p0.mul
            if (mul.isZero()) {
                m.remove(p1.base)
            } else {
                m[p1.base] = Part(p1.base, mul)
            }
        }
        cur = Eq(m.values.toList(), cur.x + def.x * p0.mul, cur.y + def.y * p0.mul)
    }

    println("ANSWER $target = ${cur.x},${cur.y}")
}
