package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Ambassador Laquatus — Torment #23
 * {1}{U}{U} · Legendary Creature — Merfolk Wizard · 1/3
 *
 * {3}: Target player mills three cards.
 *
 * A repeatable [Patterns.Library.mill] pointed at a target player — Brain Freeze's effect on a
 * mana-only activated ability, so it can be used any number of times at instant speed.
 */
val AmbassadorLaquatus = card("Ambassador Laquatus") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Merfolk Wizard"
    power = 1
    toughness = 3
    oracleText = "{3}: Target player mills three cards."

    activatedAbility {
        cost = Costs.Mana("{3}")
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(3, player)
        description = "{3}: Target player mills three cards."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Eric Peterson"
        flavorText = "\"He smiles with poisoned lips.\"\n—Empress Llawan"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/887cac61-2001-4bd1-aeeb-20149ebc5856.jpg?1783945165"
    }
}
