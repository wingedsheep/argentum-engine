package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RmsTitanic = card("RMS Titanic") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact — Vehicle"
    power = 7
    toughness = 1
    oracleText = "Flying, trample\n" +
        "When RMS Titanic deals combat damage to a player, sacrifice it and create that many Treasure " +
        "tokens.\n" +
        "Crew 3 (Tap any number of creatures you control with total power 3 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.SacrificeTarget(EffectTarget.Self) then Effects.CreateTreasure(DynamicAmounts.triggerDamageAmount())
    }

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Henry Peters"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f5bcf60-f956-4e0d-beb7-a7f5c1c83692.jpg?1783914649"
    }
}
