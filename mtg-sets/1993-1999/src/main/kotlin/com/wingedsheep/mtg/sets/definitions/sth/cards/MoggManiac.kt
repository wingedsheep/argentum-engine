package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MoggManiac = card("Mogg Maniac") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature is dealt damage, it deals that much damage to target opponent or " +
        "planeswalker."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        val t = target(Targets.OpponentOrPlaneswalker)
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Brian Snõddy"
        flavorText = "Stand clear if he gets an itch."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddd33c58-f25d-4117-a266-75a91e9ddc75.jpg?1783946553"
        ruling("2004-10-04", "If it blocks a trample creature, it only gets dealt damage equal to what is assigned to it. This means it will likely only get to deal 1 damage to the opponent.")
    }
}
