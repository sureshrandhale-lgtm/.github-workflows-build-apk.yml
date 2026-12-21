package com.example.ui.state

sealed class AppDestination {
    // Primary top-level tabs (NavigationBar / NavigationRail)
    data object Hq : AppDestination()
    data object Cases : AppDestination()
    data object Board : AppDestination()
    data object Profile : AppDestination()

    // Interactive gameplay & sub-screens (with BackHandler support)
    data class Investigation(val caseId: String) : AppDestination()
    data class Interrogation(val caseId: String, val initialSuspectId: String? = null) : AppDestination()
    data object EvidenceLab : AppDestination()
    data object MasterMind : AppDestination()
    data object Settings : AppDestination()
    data object Tutorial : AppDestination()
}
