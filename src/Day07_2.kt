fun main() {
    val ls = readInput("Day07").map {
        val t = it.split(" ")
        val name = t[0]
        check(t[1] == "is")
        when (t[2]) {
            "at" -> {
                val (x, y) = t[3].split(",").map { it.toInt() }
                Fix(name, x, y)
            }

            "between" -> {
                check(t[4] == "and")
                Mid(name, t[3], t[5])
            }

            else -> {
                check(t[3] == "from")
                val (x, y) = t[2].split(",").map { it.toInt() }
                Ofs(name, x, y, t[4])
            }
        }
    }

    val target = if (ls.size > 8) /*real*/ "X" else /*test*/ "SHOVEL"

    val eqs = HashSet<Eq>()
    val known = HashMap<String, Pt>()

    val dsuRoot = HashMap<String,String>()
    val dsuDepth = HashMap<String,Int>()

    val defs = HashMap<Eq, HashSet<String>>()

    fun root(n: String): String {
        var cur = n
        while (true) {
            cur = dsuRoot[cur] ?: break
        }
        return cur
    }

    fun fix(name: String, x: Rat, y: Rat) {
        val r = root(name)
        known[r]?.let {
            check(it.x == x && it.y == y)
            return
        }
        println("FIX: $r = $x,$y")
        known[r] = Pt(x, y)
    }

    fun joinEq(n1: String, n2: String) {
        val r1 = root(n1)
        val r2 = root(n2)
        if (r1 == r2) return
        val d1 = dsuDepth.getOrDefault(r1, 0)
        val d2 = dsuDepth.getOrDefault(r2, 0)
        if (d1 < d2) {
            dsuRoot[r1] = r2
        } else if (d2 < d1) {
            dsuRoot[r2] = r1
        } else {
            dsuRoot[r1] = r2
            dsuDepth[r2] = d1 + 1
        }
        known[n1]?.let { fix(n2, it.x, it.y) }
        known[n2]?.let { fix(n1, it.x, it.y) }
        println("EQUIVALENCE: $n1 == $n2")
    }

    fun buildDef(p0: Part, eq: Eq): Eq {
        val d = -p0.mul
        val df = ArrayList<Part>()
        for (p1 in eq.f) if (p1 != p0) {
            df += Part(p1.base, p1.mul / d)
        }
        val def = Eq(df, eq.x / d, eq.y / d)
        return def
    }

    fun add(eq0: Eq): Boolean {
        var sx = eq0.x
        var sy = eq0.y
        val rp = ArrayList<Part>()
        for (p in eq0.f) {
            val r = root(p.base)
            val k = known[r]
            if (k == null) {
                rp += Part(r, p.mul)
            } else {
                sx += k.x * p.mul
                sy += k.y * p.mul
            }
        }
        if (rp.isEmpty()) {
            check(sx.isZero() && sy.isZero())
            return true
        }
        val p = rp.singleOrNull()
        if (p != null) {
            fix(root(p.base), -sx / p.mul, -sy / p.mul)
            return true
        }
        val eq1 = Eq(rp.sortedBy { it.base }, sx, sy)
        if (eq1 in eqs) return false
        eqs += eq1
        var changed = false
        for (p0 in eq1.f) {
            val name = p0.base
            val def = buildDef(p0, eq1)
            val set = defs.getOrPut(def) { HashSet() }
            if (name !in set && set.isNotEmpty()) {
                for (other in set) {
                    joinEq(other, name)
                }
                changed = true
            }
            set += name
        }
        return changed || eq1 != eq0
    }

    for (l in ls) {
        when (l) {
            is Fix -> fix(l.name, r(l.x),  r(l.y))
            is Ofs -> add(Eq(listOf(Part(l.name, r(-1)), Part(l.base)), r(l.x), r(l.y)))
            is Mid -> add(Eq(listOf(Part(l.name, r(-2)), Part(l.na), Part(l.nb))))
        }
    }

    while (root(target) !in known) {
        var changed = false
        val orig = eqs.toList()
        eqs.clear()
        for (eq in orig) {
            if (add(eq)) changed = true
        }
        if (changed) continue

        // elimination
        val rt = root(target)
        val v = eqs
            .flatMap { it.f.map { it.base } }
            .groupingBy { it }.eachCount().toList()
            .firstOrNull { it.first != rt }?.first ?: break
        println("ELIMINATING $v")
        val baseEqs = HashSet<Eq>()
        val defs = ArrayList<Eq>()
        for (eq in eqs) for (p0 in eq.f) if (p0.base == v) {
            baseEqs += eq
            val def = buildDef(p0, eq)
            defs += def
            println(" -> $v = $def")
        }
        eqs -= baseEqs
        val eq0 = defs[0]
        for (eq1 in defs.drop(1)) {
            val sx = eq0.x - eq1.x
            val sy = eq0.y - eq1.y
            val ss = HashMap<String, Rat>()
            for (p in eq0.f) {
                ss[p.base] = p.mul
            }
            for (p in eq1.f) {
                ss[p.base] = ss.getOrDefault(p.base, Rat.ZERO) - p.mul
            }
            val f = ss.toList().filter { it.second != Rat.ZERO }.map { Part(it.first, it.second) }
            if (f.isEmpty()) {
                check(sx.isZero() && sy.isZero())
                continue
            }
            add(Eq(f, sx, sy))
        }
    }
    val s = known[root(target)]
    if (s == null) {
        println("!!! Answer is NOT FOUND !!!")
    } else {
        println("ANSWER $target = ${s.x},${s.y}")
    }
}

data class Pt(val x: Rat, val y: Rat) {
    override fun toString(): String = "($x,$y)"
}

data class Part(val base: String, val mul: Rat = Rat.ONE) {
    override fun toString(): String = when {
        mul.isOne() -> base
        mul.isMinusOne() -> "-$base"
        else -> "$mul*$base"
    }
}

data class Eq(val f: List<Part>, val x: Rat = Rat.ZERO, val y: Rat = Rat.ZERO) {
    override fun toString(): String {
        var s = f.joinToString(" + ")
        if (!x.isZero() || !y.isZero()) s += " + ($x,$y)"
        return s
    }
}
