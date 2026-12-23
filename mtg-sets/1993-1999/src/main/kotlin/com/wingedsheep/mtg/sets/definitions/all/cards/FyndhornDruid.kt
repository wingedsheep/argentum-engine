package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FyndhornDruid = card("Fyndhorn Druid") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 2
    toughness = 2
    oracleText = "When this creature dies, if it was blocked this turn, you gain 4 life."

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Any.wasBlockedThisTurn())
        effect = Effects.GainLife(4)
        description = "When this creature dies, if it was blocked this turn, you gain 4 life."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90a"
        artist = "Rob Alexander"
        flavorText = "\"All struggles ultimately require sacrifice. It's just that some sacrifices are dearer than others.\"\n—Jaeuhl Carthalion, Juniper Order Advocate"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/778b028f-fa4e-4638-82b4-fb287223ea20.jpg?1783947172"
    }
}
