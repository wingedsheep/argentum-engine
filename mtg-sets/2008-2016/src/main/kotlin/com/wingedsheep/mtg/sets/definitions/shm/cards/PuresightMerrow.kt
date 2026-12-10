package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Puresight Merrow
 * {W/U}{W/U}
 * Creature — Merfolk Wizard
 * 2/2
 *
 * {W/U}, {Q}: Look at the top card of your library. You may exile that card.
 * ({Q} is the untap symbol.)
 *
 * - `{Q}` is [Costs.Untap]: the Merrow must already be tapped to pay it, and it is gated behind
 *   summoning sickness exactly like `{T}`.
 * - The look is a private peek (Gather top 1), the "may" is a `chooseUpTo(1)` over that card, and a
 *   declined card is never gathered out, so it stays on top of the library.
 */
val PuresightMerrow = card("Puresight Merrow") {
    manaCost = "{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "{W/U}, {Q}: Look at the top card of your library. You may exile that card. " +
        "({Q} is the untap symbol.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W/U}"), Costs.Untap)
        effect = Effects.Pipeline {
            val looked = gather(CardSource.TopOfLibrary(1))
            val toExile = chooseUpTo(
                1,
                from = looked,
                selectedLabel = "Exile",
                remainderLabel = "Leave on top of your library"
            )
            exile(toExile)
        }
        description = "{W/U}, {Q}: Look at the top card of your library. You may exile that card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Carl Critchlow"
        flavorText = "Stripped of his sight, he was free to see only the ideal."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77f25680-d1b3-4bf6-83e2-2eea0b5419ad.jpg?1783942736"
        ruling("2008-05-01", "If the permanent is already untapped, you can't activate its {Q} ability. That's because you can't pay the \"Untap this permanent\" cost.")
        ruling("2008-05-01", "If a creature with an {Q} ability hasn't been under your control since your most recent turn began, you can't activate that ability, unless the creature has haste.")
    }
}
