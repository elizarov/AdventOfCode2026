fun main() {
    val ls = readInput("Day07").map {
        val t = it.split(" ")
        val name = t[0]
        check(t[1] == "is")
        when(t[2]) {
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
    val desc = ls.associateBy { it.name }
    val known = HashMap<String, Fix>()
    for (l in ls) if (l is Fix) known[l.name] = l
    fun find(name: String): Fix {
        known[name]?.let { return it }
        val l = desc[name]!!
        val res = when (l) {
            is Fix -> l
            is Ofs -> {
                val b = find(l.base)
                Fix(name, b.x + l.x, b.y + l.y)
            }
            is Mid -> {
                val a = find(l.na)
                val b = find(l.nb)
                Fix(name, (a.x + b.x) / 2, (a.y + b.y) / 2)
            }
        }
        known[name] = res
        return res
    }
    val s = find("SHOVEL")
    println("${s.x},${s.y}")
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
