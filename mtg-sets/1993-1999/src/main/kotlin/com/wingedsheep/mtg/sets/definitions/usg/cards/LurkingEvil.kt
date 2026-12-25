package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.references.Player

val LurkingEvil = card("Lurking Evil") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Pay half your life, rounded up: This enchantment becomes a 4/4 Phyrexian Horror creature with " +
        "flying."

    activatedAbility {
        cost = Costs.PayLife(DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2)
        effect = Effects.BecomeCreature(
            power = 4, toughness = 4,
            creatureTypes = setOf("Phyrexian", "Horror"),
            removeTypes = setOf("ENCHANTMENT"),
            keywords = setOf(Keyword.FLYING),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Scott Kirschner"
        flavorText = "\"Ash is our air, darkness our flesh.\"\n—*Phyrexian Scriptures*"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5ef7201-4443-4a77-b9e1-6f1f39e8f993.jpg?1783946343"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "If you have zero or negative life, half your life is zero, so it costs nothing to use the ability.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
    }
}
