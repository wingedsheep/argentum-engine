package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val Jackdaw = card("Jackdaw") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Legendary Artifact — Vehicle"
    power = 4
    toughness = 4
    oracleText = "Whenever Jackdaw deals combat damage to a player, you may discard your hand. If you do, draw a card for each artifact you control.\n" +
        "Crew 3"

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        optional = true
        effect = Patterns.Hand.discardHand() then
            Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count())
    }

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Evan Shipard"
        flavorText = "\"Now you're ready to sail for the Horn,\nWeigh, hey, roll and go!\"\n—\"Randy Dandy Oh\""
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63056bb9-e825-418a-a8ff-692980aa65fe.jpg?1783910971"
        ruling("2024-07-05", "If you have no cards in hand as Jackdaw’s first ability resolves, you may still choose to discard your hand.")
    }
}
