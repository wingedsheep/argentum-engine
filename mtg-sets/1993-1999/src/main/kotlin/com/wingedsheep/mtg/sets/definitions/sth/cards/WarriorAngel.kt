package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WarriorAngel = card("Warrior Angel") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel Warrior"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature deals damage, you gain that much life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Brom"
        flavorText = "She represents not hope, but hope's desperate fury."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81d2c6e3-e556-4cc6-94b6-fdbc62d6853e.jpg?1783946570"
    }
}
