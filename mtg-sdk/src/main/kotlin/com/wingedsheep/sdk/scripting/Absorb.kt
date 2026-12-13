package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.CardDefinition

/**
 * Absorb N (CR 702.64) as pure data. "Absorb N" means "If a source would deal damage to this
 * creature, prevent N of that damage" — a static prevention effect the engine applies from the
 * keyword itself, so a card declares the keyword and nothing else.
 *
 * - **Printed**: `keywordAbility(KeywordAbility.absorb(n))`, live while the projected bare `ABSORB`
 *   keyword survives.
 * - **Granted** ("All Sliver creatures have absorb 1", Lymph Sliver): the projected keyword
 *   [grantedKeyword] `ABSORB_<n>`, via `GrantKeyword(KeywordAbility.grantedAbsorb(n), …)`.
 *
 * Like [Renown] and unlike [Bushido], grants are never summed: each instance applies separately
 * (CR 702.64c), so another replacement effect can be applied between two of them.
 */
object Absorb {

    private val GRANTED_PREFIX = "${Keyword.ABSORB.name}_"

    /** The projected keyword a granted "absorb [n]" floats — `ABSORB_<n>`. */
    fun grantedKeyword(n: Int): String = "$GRANTED_PREFIX$n"

    /** The N of a projected granted-absorb keyword string, or null when [keyword] isn't one. */
    fun grantedN(keyword: String): Int? =
        if (keyword.startsWith(GRANTED_PREFIX)) keyword.substring(GRANTED_PREFIX.length).toIntOrNull()?.takeIf { it > 0 }
        else null

    /** The N of every printed `Absorb N` on a card, one entry per instance (CR 702.64c). */
    fun printedCounts(cardDef: CardDefinition): List<Int> =
        cardDef.keywordAbilities
            .filterIsInstance<KeywordAbility.Numeric>()
            .filter { it.keyword == Keyword.ABSORB && it.n > 0 }
            .map { it.n }
}
