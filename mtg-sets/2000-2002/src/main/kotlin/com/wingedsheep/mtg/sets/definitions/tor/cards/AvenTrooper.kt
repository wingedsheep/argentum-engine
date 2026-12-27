package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Aven Trooper
 * {3}{W}
 * Creature — Bird Soldier
 * 1/1
 * Flying
 * {2}{W}, Discard a card: This creature gets +1/+2 until end of turn.
 */
val AvenTrooper = card("Aven Trooper") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Soldier"
    oracleText = "Flying\n{2}{W}, Discard a card: This creature gets +1/+2 until end of turn."
    power = 1
    toughness = 1
    keywords(Keyword.FLYING)
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}"), Costs.DiscardCard)
        effect = Effects.ModifyStats(1, 2, EffectTarget.Self)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Greg Staples"
        flavorText = "The very skies seethe with the aven's hatred for the Cabal."
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79c8f774-6d4f-4fd0-85c0-26ef713e6b89.jpg"
    }
}
