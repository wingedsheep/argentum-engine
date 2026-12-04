package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.scripting.DamageCantBePrevented
import com.wingedsheep.sdk.scripting.ReplacementEffect

/**
 * Reads a standing "damage can't be prevented" (Leyline of Punishment, Sunspine Lynx, Spider-Punk —
 * [DamageCantBePrevented]): the opponent's fogs, damage shields and protection stop blunting our
 * burn and attacks. Its payoff is damage that would have been prevented, which no board simulation
 * sees, so it reads as [IntentTag.PREVENTION_LOCK].
 */
internal object PreventionLocks {
    fun reads(replacement: ReplacementEffect): Boolean = replacement is DamageCantBePrevented
}
