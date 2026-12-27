package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Centaur Veteran
 * {5}{G}
 * Creature — Centaur
 * 3/3
 * Trample
 * {G}, Discard a card: Regenerate this creature.
 */
val CentaurVeteran = card("Centaur Veteran") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur"
    oracleText = "Trample\n{G}, Discard a card: Regenerate this creature."
    power = 3
    toughness = 3
    keywords(Keyword.TRAMPLE)
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.DiscardCard)
        effect = Effects.Regenerate(EffectTarget.Self)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Mark Zug"
        flavorText = "He wears his scars like badges of honor, warning his foes that he's not easily defeated."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a83903c1-40fe-47a5-8bcc-2f0877c58225.jpg"
    }
}
