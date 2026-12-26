package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TestamentOfFaith = card("Testament of Faith") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{X}: This enchantment becomes an X/X Wall creature with defender in addition to its other types " +
        "until end of turn."

    activatedAbility {
        cost = Costs.Mana("{X}")
        effect = Effects.BecomeCreature(
            power = DynamicAmounts.xValue(),
            toughness = DynamicAmounts.xValue(),
            creatureTypes = setOf("Wall"),
            keywords = setOf(Keyword.DEFENDER)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Roger Raupp"
        flavorText = "\"Belief in the Ancestor is admirable, but our enemies often demand something more . . . tangible.\"\n—Pianna, nomad captain"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f399b371-fed0-42b8-8f95-5d76fdbe193d.jpg?1783945269"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
