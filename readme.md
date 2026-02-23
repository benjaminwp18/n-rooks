# n-rooks

[RookBoard.kt](src/main/kotlin/RookBoard.kt) solves [N-Rooks](https://en.wikipedia.org/wiki/Rook_polynomial) problems in $n\geq1$ dimensional space with constraint satisfaction provided by [Choco-solver](https://choco-solver.org/). It also accepts other constraints (i.e. known rook positions).

[MurdleRooks.kt](src/main/kotlin/MurdleRooks.kt) solves [Murdles](https://murdle.com/) (person-place-weapon murder logic puzzles) by reducing them to 3D N-Rooks problems.

[Murdle.kt](src/main/kotlin/Murdle.kt) was an ugly first attempt at Murdle constraint satisfaction with an internal representation closer to the 2D boolean matrices used by the creator of Murdles.

[Main.kt](src/main/kotlin/Main.kt) demos the very Kotlin-y interface for Murdle & MurdleRooks.