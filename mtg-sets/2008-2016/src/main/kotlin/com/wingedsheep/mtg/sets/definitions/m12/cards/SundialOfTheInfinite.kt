package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

/**
 * Sundial of the Infinite
 * {2}
 * Artifact
 *
 * {1}, {T}: End the turn. Activate only during your turn.
 *
 * [Effects.EndTheTurn] always ends the active player's turn (CR 724.1) — exiling the stack,
 * including this ability, then skipping to the cleanup step. The activation restriction keeps it
 * to its controller's own turn.
 */
val SundialOfTheInfinite = card("Sundial of the Infinite") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: End the turn. Activate only during your turn. (Exile all spells and " +
        "abilities from the stack. Discard down to your maximum hand size. Damage wears off, and " +
        "\"this turn\" and \"until end of turn\" effects end.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
        effect = Effects.EndTheTurn
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36d3da9c-cb7a-4cea-b6e6-6722bd16c73c.jpg?1783941047"
    }
}
