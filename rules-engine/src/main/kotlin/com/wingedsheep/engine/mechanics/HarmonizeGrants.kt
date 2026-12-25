package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Single source of truth for "does this card have harmonize, and at what cost?" — used by every
 * harmonize read site in the cast-from-graveyard enumerator, cast and alternative-payment handlers.
 *
 * Harmonize (CR 702.180) can be either printed on the card ([KeywordAbility.Harmonize] in the
 * card's keyword abilities) or granted at runtime to a specific card entity (Songcrafter Mage:
 * "target instant or sorcery card in your graveyard gains harmonize until end of turn"). Routing
 * all call sites through here keeps the two sources consistent so a granted harmonize behaves
 * identically to a printed one (cost, tap-for-power reduction, exile on resolution).
 */
object HarmonizeGrants {

    /** Distinct payments, printed first and then newest grant first, as for flashback. */
    fun availableHarmonize(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition?,
        castAs: CardDefinition? = null,
    ): List<KeywordAbility.Harmonize> = buildList<KeywordAbility.Harmonize> {
        val projected = state.projectedState
        if (!projected.hasLostAbilitiesInGraveyard(cardId)) {
            for (ability in cardDef?.keywordAbilities.orEmpty()) {
                if (ability is KeywordAbility.Harmonize) add(ability)
            }
        }
        // A later grant survives an effect that removed the card's abilities in the graveyard.
        for (grant in state.grantedKeywordAbilities.asReversed()) {
            if (grant.entityId == cardId && grant.ability is KeywordAbility.Harmonize &&
                !projected.graveyardGrantLost(cardId, grant.timestamp)) {
                (grant.abilityFor(state, cardDef, castAs) as? KeywordAbility.Harmonize)?.let { add(it) }
            }
        }
    }.let { if (it.size < 2) it else it.distinct() }

    /** A cast without an explicit payment keeps its old default. A selected cost must still exist. */
    fun effectiveHarmonize(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition?,
        selected: KeywordAbility.Harmonize? = null,
    ): KeywordAbility.Harmonize? = availableHarmonize(state, cardId, cardDef)
        .firstOrNull { selected == null || it == selected }
}
