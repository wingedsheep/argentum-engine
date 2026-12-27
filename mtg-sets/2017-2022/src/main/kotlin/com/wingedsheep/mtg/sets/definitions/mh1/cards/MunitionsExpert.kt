package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MunitionsExpert = card("Munitions Expert") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "Flash\n" +
        "When this creature enters, you may have it deal damage to target creature or planeswalker equal to the number of Goblins you control."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.CreatureOrPlaneswalker)
        effect = Effects.May(Effects.DealDamage(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Goblin")).count(), t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "209"
        artist = "Jesper Ejsing"
        flavorText = "When dealing with goblins, if it isn't nailed down, it's headed your way."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8572dfd-9da1-4727-b549-47f9b119f6ac.jpg?1783933080"
        ruling("2019-06-14", "The number of Goblins you control is counted only as Munitions Expert’s ability resolves. If Munitions Expert is still on the battlefield, it will count itself.")
    }
}
