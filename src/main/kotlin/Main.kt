package murdle

fun main() {
//    solver.printStatistics()
//    solver.showSolutions()

//    with(Murdle(
//        arrayOf("Dame", "Deacon", "Earl"),
//        arrayOf("Manor", "Chapel", "Ruins"),
//        arrayOf("Cyanide", "Shears", "Yarn")
//    )) {
//        investigate(
//            "Cyanide" at "Chapel",
//            "Dame" notAt "Manor",
//            "Earl" notHad "Shears",
//            "Deacon" at "Ruins"
//        )
//        solve(weapon="Yarn")
//    }

//    with(Murdle(
//        arrayOf("Chairman", "Midnight", "Dame"),
//        arrayOf("Derrick", "Offices", "Ruins"),
//        arrayOf("Crowbar", "Rebar", "Drum")
//    )) {
//        investigate(
//            "Drum" notAt "Ruins",
//            "Chairman" had "Drum" or ("Crowbar" at "Derrick"),
//            "Dame" notAt "Ruins",
//            "Midnight" notAt "Offices",
//            "Dame" notAt "Offices"
//        )
//        solve(weapon="Rebar")
//    }

//    with(Murdle(
//        arrayOf("Raspberry", "Copper", "Rose"),
//        arrayOf("Rock", "Ruins", "Road"),
//        arrayOf("Shovel", "Dagger", "Spider"),
//    )) {
//        investigate(
//            "Rose" had "Shovel",
//            "Spider" notAt "Road"
//        )
//        witnesses(
//            "Rose" said ("Copper" at "Rock"),
//            "Raspberry" said ("Shovel" at "Ruins"),
//            "Copper" said ("Copper" had "Spider")
//        )
//        solve()
//    }

//    with(Murdle(
//        arrayOf("Irratino", "Azure", "Tuscany"),
//        arrayOf("Entrance", "Chamber", "Alter"),
//        arrayOf("Skull", "Arm", "Dagger")
//    )) {
//        investigate(
//            "Tuscany" notHad "Skull",
//            "Arm" at "Entrance"
//        )
//        witnesses(
//            "Irratino" said ("Dagger" at "Alter"),
//            "Azure" said ("Azure" had "Dagger"),
//            "Tuscany" said ("Azure" notAt "Chamber")
//        )
//        solve()
//    }

//    with(MurdleRooks(
//        arrayOf("Dame", "Deacon", "Earl"),
//        arrayOf("Manor", "Chapel", "Ruins"),
//        arrayOf("Cyanide", "Shears", "Yarn")
//    )) {
//        investigate(
//            "Cyanide" at "Chapel",
//            "Dame" notAt "Manor",
//            "Earl" notHad "Shears",
//            "Deacon" at "Ruins"
//        )
//        solve(weapon="Yarn")
//    }

    with(MurdleRooks(
        arrayOf("Irratino", "Azure", "Tuscany"),
        arrayOf("Entrance", "Chamber", "Alter"),
        arrayOf("Skull", "Arm", "Dagger")
    )) {
        investigate(
            "Tuscany" notHad "Skull",
            "Arm" at "Entrance"
        )
        witnesses(
            "Irratino" said ("Dagger" at "Alter"),
            "Azure" said ("Azure" had "Dagger"),
            "Tuscany" said ("Azure" notAt "Chamber")
        )
        solve()
    }
}