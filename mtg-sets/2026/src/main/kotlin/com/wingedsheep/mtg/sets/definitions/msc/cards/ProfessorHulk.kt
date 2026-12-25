package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

val ProfessorHulk = card("Professor Hulk") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Gamma Scientist Hero"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Whenever Professor Hulk deals combat damage to a player, draw that many cards."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Leroy Steinmann"
        flavorText = "The power of the Hulk and the intelligence of Bruce Banner in one."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b03fa4e-b3a1-4c23-8341-e9ce89aa872f.jpg?1783903291"
    }
}
