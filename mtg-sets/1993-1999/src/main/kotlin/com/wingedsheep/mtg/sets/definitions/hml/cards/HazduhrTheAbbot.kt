package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HazduhrTheAbbot = card("Hazduhr the Abbot") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Cleric"
    power = 2
    toughness = 5
    oracleText = "{X}, {T}: The next X damage that would be dealt this turn to target white creature you control is " +
        "dealt to Hazduhr instead."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val creature = target(TargetFilter(GameObjectFilter.Creature.withColor(Color.WHITE).youControl()))
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(creature),
            redirectTo = EffectTarget.Self,
            dynamicAmount = DynamicAmounts.xValue()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Dan Frazier"
        flavorText = "\"Soon, Serra will return and choose the Abbot's successor, else we are lost.\"\n—Gulsen, Abbey Matron"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adfd416a-dddf-40e4-acf0-84057edb7a58.jpg?1783947303"
    }
}
