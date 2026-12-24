package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GrandmotherGoby = card("Grandmother Goby") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a noncreature spell, counter that spell. Create a number of 1/1 blue Merfolk " +
        "creature tokens equal to the amount of mana spent to cast that spell."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.CounterTriggeringSpell() then Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.manaSpentOnTriggeringSpell(),
            creatureTypes = setOf("Merfolk"),
            colors = setOf(Color.BLUE),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "DiTerlizzi"
        flavorText = "She wraps the fry nursery in nullwater so the ruckus of wayward mages doesn't bother the little ones."
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4133c12-436c-49d2-b1b2-30103d073168.jpg?1796744268"
    }
}
