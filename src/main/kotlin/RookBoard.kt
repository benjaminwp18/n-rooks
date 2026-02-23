package murdle

import org.chocosolver.solver.Model
import org.chocosolver.solver.Solution
import org.chocosolver.solver.constraints.Constraint
import org.chocosolver.solver.constraints.nary.alldifferent.AllDifferent
import org.chocosolver.solver.search.strategy.Search
import org.chocosolver.solver.variables.IntVar

class RookBoard(val numRooks: Int, numDimensions: Int, dimensionUpperBound: Int, val debug: Boolean = true) {
    val model = Model("RookBoard")
    val rooks: Array<Array<IntVar>> = model.intVarMatrix(numRooks, numDimensions, 0, dimensionUpperBound)

    init {
        // No 2 rooks with the same value for a given dimension
        for (dim in 0..<numDimensions) {
            model.allDifferent(getCoordsForDim(dim), AllDifferent.DEFAULT).post()
        }
    }

    /**
     * Solve this N-Rooks problem and return all possible solutions
     * @param uniqueOnly whether to filter solutions so only unique combinations of rooks are kept
     * @return all possible solutions to this N-Rooks problem
     */
    fun solve(uniqueOnly: Boolean = false): Array<Solution> {
        val solver = model.solver
        val solutions: MutableList<Solution> = mutableListOf()
        solver.setSearch(Search.inputOrderLBSearch(*rooks.flatten().toTypedArray()))

        solutionLoop@while (solver.solve()) {
            val solution = Solution(model).record()
            if (uniqueOnly) {
                for (oldSolution in solutions) {
                    if (solution.equivalentTo(oldSolution)) {
                        continue@solutionLoop
                    }
                }
            }
            solutions.add(solution)
            debugSolution(solution)
        }

        if (debug) {
            println("Found ${solutions.size} possible solutions to constraints")
        }
        return solutions.toTypedArray()
    }

    /**
     * Post further constraints to this N-Rooks problem (e.g. known positions of some rooks)
     * @param constraints the constraints to add
     */
    fun constrain(vararg constraints: Constraint) = constraints.forEach(Constraint::post)

    fun hasMatchingRooks(partialRook: Array<Int?>, numMatches: Int)  =
        this.hasMatchingRooks(partialRook.withIndex().associate { it.index to it.value }, numMatches)

    fun hasMatchingRooks(partialRook: Map<Int, Int?>, numMatches: Int): Constraint {
        val flags = model.boolVarArray(numRooks)

        for ((i, rook) in rooks.withIndex()) {
            rook.matchesPartialRook(partialRook).reifyWith(flags[i])
        }

        return model.sum(flags, "=", numMatches)
    }

    private fun Array<IntVar>.matchesPartialRook(partialRook: Array<Int?>) =
        this.matchesPartialRook(partialRook.withIndex().associate { it.index to it.value })

    private fun Array<IntVar>.matchesPartialRook(partialRook: Map<Int, Int?>): Constraint {
        val constraints: MutableList<Constraint> = mutableListOf()

        for ((dimIdx, coordValue) in partialRook.entries) {
            if (this.size <= dimIdx) {
                throw IllegalArgumentException("Partial rook indexes to $dimIdx, which is outside rook of size ${this.size}")
            }
            else if (dimIdx < 0) {
                throw IllegalArgumentException("Partial rook indexes to $dimIdx < 0")
            }
            else if (coordValue != null) {
                constraints.add(this[dimIdx].eq(coordValue).decompose())
            }
        }

        return model.and(*constraints.toTypedArray())
    }

    private fun Solution.equivalentTo(that: Solution): Boolean {
        val unmatched = mutableMapOf<List<Int>, Boolean>()

        for (rook in rooks) {
            val thisRook = rook.map { this.getIntVal(it) }
            val thatRook = rook.map { that.getIntVal(it) }

            unmatched[thisRook] = !unmatched.getOrElse(thisRook) { false }
            unmatched[thatRook] = !unmatched.getOrElse(thatRook) { false }
        }

        for (rookUnmatched in unmatched.values) {
            if (rookUnmatched) {
                return false
            }
        }

        return true
    }

    private fun getCoordsForDim(dim: Int): Array<IntVar> = rooks.map { it[dim] }.toTypedArray()

    private fun debugSolution(solution: Solution) {
        if (!debug) {
            return
        }

        val sb = StringBuilder()
        rooks.joinTo(
            buffer = sb, separator = "), (", prefix = "(", postfix = ")",
            transform = { rook -> rook.joinToString(separator = ",",
                transform = { intVar -> solution.getIntVal(intVar).toString() }) }
        )
        println(sb)
    }
}