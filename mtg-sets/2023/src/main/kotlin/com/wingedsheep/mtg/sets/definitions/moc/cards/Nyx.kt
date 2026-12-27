package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Nyx = card("Nyx") {
    colorIdentity = ""
    typeLine = "Plane — Theros"
    oracleText = "Nontoken creatures are enchantments in addition to their other types.\nConstellation — Whenever an enchantment you control enters, you gain 1 life.\nWhenever chaos ensues, choose a color. Add an amount of mana of that color equal to your devotion to that color."

    staticAbility {
        ability = GrantCardType("Enchantment", GroupFilter(GameObjectFilter.Creature.nontoken()))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
        effect = Effects.GainLife(1)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.AddAnyColorMana(DynamicAmounts.devotionToChosenColor())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8da872d-55e0-4596-ba8e-f9ff7b2c0a86.jpg?1783917264"
        ruling("2023-04-14", "The chaos ability isn’t a mana ability. It uses the stack and can be responded to. You choose the color as the ability resolves. Once the ability starts resolving and you’ve chosen a color, it’s too late for anyone to respond and change your devotion to any color.")
        ruling("2023-04-14", "A player’s devotion to a color is equal to the number of mana symbols of that color among the mana costs of permanents that player controls.")
        ruling("2023-04-14", "Nyx’s first ability will apply to nontoken creatures from the moment they enter the battlefield. Notably, a nontoken creature entering the battlefield will cause the constellation ability to trigger.")
    }
}
