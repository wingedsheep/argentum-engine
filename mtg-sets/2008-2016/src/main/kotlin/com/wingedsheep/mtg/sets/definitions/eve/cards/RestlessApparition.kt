package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Restless Apparition
 * {W/B}{W/B}{W/B}
 * Creature — Spirit
 * 2/2
 * {W/B}{W/B}{W/B}: This creature gets +3/+3 until end of turn.
 * Persist
 */
val RestlessApparition = card("Restless Apparition") {
    manaCost = "{W/B}{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "{W/B}{W/B}{W/B}: This creature gets +3/+3 until end of turn.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.PERSIST)

    activatedAbility {
        cost = Costs.Mana("{W/B}{W/B}{W/B}")
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self)
        description = "{W/B}{W/B}{W/B}: This creature gets +3/+3 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Jeff Easley"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc6480d0-17c5-4ac2-afb2-4d44f089de22.jpg"
    }
}
