package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LurkingJackals = card("Lurking Jackals") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When an opponent has 10 or less life, if this permanent is an enchantment, it becomes a 3/2 " +
        "Jackal creature."

    stateTriggeredAbility {
        val isEnchantment = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        condition = Conditions.All(Conditions.AnOpponentLifeAtMost(10), isEnchantment)
        effect = Effects.If(
            isEnchantment,
            then = Effects.BecomeCreature(
                power = 3, toughness = 2,
                creatureTypes = setOf("Jackal"),
                removeTypes = setOf("ENCHANTMENT"),
                duration = Duration.Permanent
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Greg Staples"
        flavorText = "Often it's not the hunter or the hunted but the opportunist who thrives in Rath."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97d082d8-f401-47ad-845c-77776ee647ba.jpg?1783946073"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "Once it becomes a creature, it will not change back into an enchantment if your opponent's life total goes back above 10.")
        ruling("2004-10-04", "Once it becomes a creature, it is no longer an enchantment.")
    }
}
