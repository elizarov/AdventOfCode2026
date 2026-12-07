fun read07Input(): List<Loc> = readInput("Day07").map {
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

sealed class Loc {
    abstract val name: String
}

data class Fix(override val name: String, val x: Int, val y: Int) : Loc() {
    override fun toString(): String = "$name = $x,$y"
}

data class Ofs(override val name: String, val x: Int, val y: Int, val base: String, val div: Int = 1) : Loc() {
    override fun toString(): String = if (div == 1) "$name = $base + $x,$y" else "$name = ($base + $x,$y) / $div"
}

data class Mid(override val name: String, val na: String, val nb: String) : Loc() {
    override fun toString(): String = "$name = between $na and $nb"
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

fun buildDef(p0: Part, eq: Eq): Eq {
    val d = -p0.mul
    val df = ArrayList<Part>()
    for (p1 in eq.f) if (p1 != p0) {
        df += Part(p1.base, p1.mul / d)
    }
    val def = Eq(df, eq.x / d, eq.y / d)
    return def
}


