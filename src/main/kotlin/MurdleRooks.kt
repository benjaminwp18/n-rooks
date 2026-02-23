package murdle

import org.chocosolver.solver.Solution
import org.chocosolver.solver.constraints.Constraint
import org.chocosolver.solver.variables.BoolVar

class MurdleRooks(val people: Array<String>, val locations: Array<String>, val weapons: Array<String>) {
    private val numDimensions = 3
    private val board = RookBoard(people.size, numDimensions, people.size - 1, true)
    lateinit var witnessFlags: Array<BoolVar>
    var lierIdx: Int? = null

    init {
        if (people.size != locations.size || locations.size != weapons.size) {
            throw IllegalArgumentException("People (len=${people.size}), locations (len=${locations.size}), and weapons (${weapons.size}) lists must all be the same length.")
        }
    }

    private enum class Dimension(val index: Int) {
        PERSON(0), LOCATION(1), WEAPON(2)
    }

    private fun boardHasMatchingRook(person: String?, location: String?, weapon: String?, numMatches: Int) =
        board.hasMatchingRooks(mapOf(
            Dimension.PERSON.index to if (person == null) null else people.indexOfOrThrow(person),
            Dimension.WEAPON.index to if (weapon == null) null else weapons.indexOfOrThrow(weapon),
            Dimension.LOCATION.index to if (location == null) null else locations.indexOfOrThrow(location)
        ), numMatches)

    fun at(obj: String, location: String, numMatches: Int): Constraint = when (obj) {
        in people -> boardHasMatchingRook(obj, location, null, numMatches)
        in weapons -> boardHasMatchingRook(null, location, obj, numMatches)
        else -> throw IllegalArgumentException("'at' must be preceded by a person or weapon, found $obj")
    }

    infix fun String.at(location: String) = at(this, location, 1)
    infix fun String.notAt(location: String) = at(this, location, 0)

    fun had(person: String, weapon: String, numMatches: Int): Constraint = when (person) {
        in people -> boardHasMatchingRook(person, null, weapon, numMatches)
        else -> throw IllegalArgumentException("'had' must be preceded by a person, found $person")
    }

    infix fun String.had(weapon: String) = had(this, weapon, 1)
    infix fun String.notHad(weapon: String) = had(this, weapon, 0)

    infix fun Constraint.xor(that: Constraint): Constraint = this.reify().xor(that.reify()).decompose()

    fun investigate(vararg clues: Constraint) = board.constrain(*clues)

    data class Statement(val witness: String, val constraint: Constraint)

    infix fun String.said(statement: Constraint) = Statement(this, statement)

    fun witnesses(vararg statements: Statement) {
        if (statements.size > people.size) {
            throw IllegalArgumentException("Got ${statements.size} witness statements > total ${people.size} people")
        }

        witnessFlags = board.model.boolVarArray("WitnessFlags", people.size)

        for (statement in statements) {
            val personIdx = people.indexOfOrThrow(statement.witness)
            statement.constraint.reifyWith(witnessFlags[personIdx])
        }

        // Require all but one witness statements to be true (one lier)
        board.model.sum(witnessFlags, "=", witnessFlags.size - 1).post()
    }

    private fun solveConstraints(): Solution {
        val solutions = board.solve(true)

        if (solutions.size != 1) {
            throw RuntimeException("Found ${solutions.size} != 1 possible solutions to the Murdle")
        }

        println("Found 1 possible solution to the Murdle")
        val solution = solutions[0]

        if (this::witnessFlags.isInitialized) {
            println("Checking witnesses")
            // Shadow local var to allow smart casting (otherwise disabled b/c of possible race conditions)
            var lierIdx: Int? = null
            for ((i, flag) in witnessFlags.withIndex()) {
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
            this.lierIdx = lierIdx
        }

        return solutions[0]
    }

    fun solve(person: String? = null, location: String? = null, weapon: String? = null) {
        val solution = solveConstraints()
        var targetValue: Int?
        var targetDimension: Dimension?

        if (this.lierIdx != null) {
            if (person != null || location != null || weapon != null) {
                throw IllegalArgumentException("Got suspected person/location/weapon AND witness statements")
            }

            targetValue = this.lierIdx
            targetDimension = Dimension.PERSON
        }
        else if (person != null) {
            targetValue = people.indexOfOrThrow(person)
            targetDimension = Dimension.PERSON
        }
        else if (location != null) {
            targetValue = locations.indexOfOrThrow(location)
            targetDimension = Dimension.LOCATION
        }
        else if (weapon != null) {
            targetValue = weapons.indexOfOrThrow(weapon)
            targetDimension = Dimension.WEAPON
        }
        else {
            throw IllegalArgumentException("Specify person, location, or weapon to solve")
        }

        var matchingRook: List<Int>? = null

        for (rook in board.rooks) {
            if (solution.getIntVal(rook[targetDimension.index]) == targetValue) {
                matchingRook = rook.map { solution.getIntVal(it) }
            }
        }

        if (matchingRook != null) {
            println("SOLUTION: ${people[matchingRook[Dimension.PERSON.index]]} in the ${locations[matchingRook[Dimension.LOCATION.index]]} with the ${weapons[matchingRook[Dimension.WEAPON.index]]}")
        }
        else {
            throw Exception("Failed to find a case matching the provided person/location/weapon")
        }
    }
}