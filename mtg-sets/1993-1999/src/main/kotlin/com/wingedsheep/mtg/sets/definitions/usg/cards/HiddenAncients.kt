package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HiddenAncients = card("Hidden Ancients") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts an enchantment spell, if this permanent is an enchantment, it becomes a " +
        "5/5 Treefolk creature."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Enchantment)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 5, toughness = 5,
            creatureTypes = setOf("Treefolk"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "260"
        artist = "Daren Bader"
        flavorText = "The only alert the invaders had was the rustling of leaves on a day without wind."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45f4f257-c04e-489f-8ffd-814bf075e7d1.jpg?1783946315"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It changes into a creature even if the spell is countered.")
    }
}
