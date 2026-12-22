package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BurningPalmEfreet = card("Burning Palm Efreet") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Efreet"
    power = 2
    toughness = 2
    oracleText = "{1}{R}{R}: This creature deals 2 damage to target creature with flying and that creature loses " +
        "flying until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}{R}{R}")
        val creature = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(2, creature) then Effects.RemoveKeyword(Keyword.FLYING, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "161"
        artist = "Dermot Power"
        flavorText = "Even the lion envies the lark."
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a194488a-1d6f-4bc3-8f30-82e2c3c91389.jpg?1783947081"
    }
}
