package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val OpalAvenger = card("Opal Avenger") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When you have 10 or less life, if this permanent is an enchantment, it becomes a 3/5 Soldier " +
        "creature."

    stateTriggeredAbility {
        val isEnchantment = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        condition = Conditions.All(isEnchantment, Conditions.LifeAtMost(10))
        effect = Effects.If(isEnchantment, then = Effects.BecomeCreature(
            power = 3, toughness = 5,
            creatureTypes = setOf("Soldier"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Edward P. Beard, Jr."
        flavorText = "As the sun grew cold in the realm, the statue grew warm."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9337bbe-e092-469d-8122-77f92e233306.jpg?1783946251"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
    }
}
