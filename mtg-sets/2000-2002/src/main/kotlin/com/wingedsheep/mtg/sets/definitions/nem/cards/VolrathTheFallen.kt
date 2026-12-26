package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VolrathTheFallen = card("Volrath the Fallen") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Phyrexian Shapeshifter"
    power = 6
    toughness = 4
    oracleText = "{1}{B}, Discard a creature card: Volrath gets +X/+X until end of turn, where X is the discarded " +
        "card's mana value."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Discard(GameObjectFilter.Creature))
        val manaValue = DynamicAmounts.discardedAsCostTotalManaValue()
        effect = Effects.ModifyStats(manaValue, manaValue, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Kev Walker"
        flavorText = "\"I stepped out. I did not step down.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08bdd66e-9ca1-456e-a61c-7c96cf6f7c56.jpg?1783945823"
    }
}
