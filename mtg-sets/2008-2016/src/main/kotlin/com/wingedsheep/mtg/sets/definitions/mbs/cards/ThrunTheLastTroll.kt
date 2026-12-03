package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thrun, the Last Troll
 * {2}{G}{G}
 * Legendary Creature — Troll Shaman
 * 4/4
 * This spell can't be countered.
 * Hexproof
 * {1}{G}: Regenerate Thrun.
 */
val ThrunTheLastTroll = card("Thrun, the Last Troll") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Troll Shaman"
    power = 4
    toughness = 4
    oracleText = "This spell can't be countered.\n" +
        "Hexproof (This creature can't be the target of spells or abilities your opponents control.)\n" +
        "{1}{G}: Regenerate Thrun."

    cantBeCountered = true
    keywords(Keyword.HEXPROOF)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "92"
        artist = "Jason Chan"
        flavorText = "His crime was silence, and now he suffers it eternally."
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d393da0-4cb6-4ae8-b747-8e6d0fa7f55a.jpg?1783941373"
    }
}
