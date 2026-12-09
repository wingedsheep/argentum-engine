package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Antler Skulkin
 * {5}
 * Artifact Creature — Scarecrow
 * 3/3
 * {2}: Target white creature gains persist until end of turn.
 */
val AntlerSkulkin = card("Antler Skulkin") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 3
    toughness = 3
    oracleText = "{2}: Target white creature gains persist until end of turn. (When it dies, if it had " +
        "no -1/-1 counters on it, return it to the battlefield under its owner's control with a " +
        "-1/-1 counter on it.)"

    activatedAbility {
        cost = Costs.Mana("{2}")
        val creature = target(TargetFilter.Creature.withColor(Color.WHITE))
        effect = Effects.GrantKeyword(Keyword.PERSIST, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "167"
        artist = "Dave Kendall"
        flavorText = "Every skull has a tale to tell, and a skulkin is many dire tales cobbled together."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca66c361-3cea-4f9c-836d-3513f05d6b22.jpg"
    }
}
