package murdle

import org.chocosolver.solver.Model
import org.chocosolver.solver.Solution
import org.chocosolver.solver.constraints.Constraint
import org.chocosolver.solver.constraints.nary.alldifferent.AllDifferent
import org.chocosolver.solver.search.strategy.Search
import org.chocosolver.solver.variables.BoolVar
import org.chocosolver.solver.variables.IntVar

class Murdle(val people: Array<String>, val locations: Array<String>, val weapons: Array<String>) {
    val model = Model("murdle")
    val pl: Array<IntVar> = model.intVarArray("PL", people.size, 0, locations.size - 1)
    val lw: Array<IntVar> = model.intVarArray("LW", locations.size, 0, weapons.size - 1)
    val wp: Array<IntVar> = model.intVarArray("WP", weapons.size, 0, people.size - 1)

    lateinit var flags: Array<BoolVar>

    data class Murder(
        var person: Int?,
        var location: Int?,
        var weapon: Int?
    )

    var murder = Murder(null, null, null)

    init {
        model.allDifferent(pl, AllDifferent.DEFAULT).post()
        model.allDifferent(lw, AllDifferent.DEFAULT).post()
        model.allDifferent(wp, AllDifferent.DEFAULT).post()

        for (p in 0..<people.size) {
            for (l in 0..<locations.size) {
                for (w in 0..<weapons.size) {
                    model.ifThen(
                        model.and(
                            model.arithm(pl[p], "=", l),
                            model.arithm(lw[l], "=", w)
                        ),
                        model.arithm(wp[w], "=", p))
                    model.ifThen(
                        model.and(
                            model.arithm(lw[l], "=", w),
                            model.arithm(wp[w], "=", p)
                        ),
                        model.arithm(pl[p], "=", l))
                    model.ifThen(
                        model.and(
                            model.arithm(wp[w], "=", p),
                            model.arithm(pl[p], "=", l)
                        ),
                        model.arithm(lw[l], "=", w))
                }
            }
        }
    }

    fun printRelations(solution: Solution) {
        for ((name, array) in arrayOf(Pair("PL", pl), Pair("LW", lw), Pair("WP", wp))) {
            print("$name={")
            for ((i, v) in array.withIndex()) {
                print("$i:${solution.getIntVal(v)}, ")
            }
            print("}  ")
        }
        print("\t\t")

        for ((name, array, strings) in arrayOf(Triple("PL", pl, Pair(people, locations)), Triple("LW", lw, Pair(locations, weapons)), Triple("WP", wp, Pair(weapons, people)))) {
            print("$name={")
            for ((i, v) in array.withIndex()) {
                print("${strings.first[i]}:${strings.second[solution.getIntVal(v)]}, ")
            }
            print("}  ")
        }
        println()
    }

    fun solveConstraints(): Solution {
        val solver = model.solver
        val solutions: MutableList<Solution> = mutableListOf()
        solver.setSearch(Search.inputOrderLBSearch(*pl, *lw, *wp))

        while (solver.solve()) {
            val solution = Solution(model).record()
            solutions.add(solution)
            printRelations(solution)

            if (this::flags.isInitialized) {
                println("Checking witnesses")
                var lierIdx: Int? = null
                for ((i, flag) in flags.withIndex()) {
                    if (solution.getIntVal(flag) == 0) {
                        if (lierIdx == null) {
                            lierIdx = i
                        }
                        else {
                            throw RuntimeException("Found too many liers in witness statements (at least ${people[lierIdx]} and ${people[i]})")
                        }
                    }
                }
                if (lierIdx == null) {
                    throw RuntimeException("Found no liers in witness statements")
                }
                println("${people[lierIdx]} is lying")
                murder.person = lierIdx
            }
        }

        if (solutions.size != 1) {
            throw RuntimeException("Found ${solutions.size} != 1 possible solutions to constraints")
        }

        println("Found 1 possible solution to constraints")
        return solutions[0]
    }

    fun solve(person: String? = null, location: String? = null, weapon: String? = null) {
        val solution = solveConstraints()

        if (person != null) murder.person = people.indexOfOrThrow(person)
        if (location != null) murder.location = locations.indexOfOrThrow(location)
        if (weapon != null) murder.weapon = weapons.indexOfOrThrow(weapon)

        if (murder.person == null && murder.location == null && murder.weapon == null) {
            throw RuntimeException("Did not get enough information about the murder")
        }

        if (murder.person == null) {
            // pl lw wp
            murder.person = solution.getIntVal(wp[murder.weapon ?: solution.getIntVal(lw[murder.location!!])])
        }
        if (murder.location == null) {
            murder.location = solution.getIntVal(pl[murder.person!!])
        }
        if (murder.weapon == null) {
            murder.weapon = solution.getIntVal(lw[murder.location!!])
        }

        println("${people[murder.person!!]} in the ${locations[murder.location!!]} with the ${weapons[murder.weapon!!]}")
    }

    fun at(obj: String, op: String, location: String): Constraint = when (obj) {
        in people -> model.arithm(pl[people.indexOfOrThrow(obj)], op, locations.indexOfOrThrow(location))
        in weapons -> model.arithm(lw[locations.indexOfOrThrow(location)], op, weapons.indexOfOrThrow(obj))
        else -> throw IllegalArgumentException("'at' must be preceded by a person or weapon, found $obj")
    }

    infix fun String.at(location: String) = at(this, "=", location)
    infix fun String.notAt(location: String) = at(this, "!=", location)

    fun had(person: String, op: String, weapon: String): Constraint = when (person) {
        in people -> model.arithm(wp[weapons.indexOfOrThrow(weapon)], op, people.indexOfOrThrow(person))
        else -> throw IllegalArgumentException("'had' must be preceded by a person, found $person")
    }

    infix fun String.had(weapon: String) = had(this, "=", weapon)
    infix fun String.notHad(weapon: String) = had(this, "!=", weapon)

    infix fun Constraint.or(that: Constraint): Constraint = this.reify().xor(that.reify()).decompose()

    data class Statement(val witness: String, val constraint: Constraint)

    infix fun String.said(statement: Constraint) = Statement(this, statement)

    fun witnesses(vararg statements: Statement) {
        if (statements.size > people.size) {
            throw IllegalArgumentException("Got ${statements.size} witness statements > total ${people.size} people")
        }

        flags = model.boolVarArray("WitnessFlags", people.size)

        for (statement in statements) {
            val personIdx = people.indexOfOrThrow(statement.witness)
            statement.constraint.reifyWith(flags[personIdx])
        }

        model.sum(flags, "=", flags.size - 1).post()
    }

    fun investigate(vararg clues: Constraint) = clues.forEach { it.post() }
}