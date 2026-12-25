package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HiddenPredators = card("Hidden Predators") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When an opponent controls a creature with power 4 or greater, if this permanent is an " +
        "enchantment, it becomes a 4/4 Beast creature."

    stateTriggeredAbility {
        val isEnchantment = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        condition = Conditions.All(
            isEnchantment,
            Conditions.OpponentControls(GameObjectFilter.Creature.powerAtLeast(4))
        )
        effect = Effects.If(
            isEnchantment,
            then = Effects.BecomeCreature(
                power = 4, toughness = 4,
                creatureTypes = setOf("Beast"),
                removeTypes = setOf("ENCHANTMENT"),
                duration = Duration.Permanent
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "263"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27f8ee86-a576-4f40-b165-be5b4558507d.jpg?1783946314"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
    }
}
