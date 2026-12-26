package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DyingWail = card("Dying Wail") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, target player discards two cards."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Brian Snõddy"
        flavorText = "This is a world of spiteful wasps that sting and kill even as they die."
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a25a472-495e-4062-b66f-c37f148b494f.jpg?1783946073"
        ruling("2004-10-04", "If they have less than 2 cards, they discard all the cards they have.")
        ruling("2004-10-04", "It only triggers on a creature going to the graveyard from the battlefield.")
    }
}
