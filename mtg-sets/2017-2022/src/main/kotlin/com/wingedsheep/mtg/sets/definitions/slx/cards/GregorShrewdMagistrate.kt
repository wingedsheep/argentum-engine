package com.wingedsheep.mtg.sets.definitions.slx.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GregorShrewdMagistrate = card("Gregor, Shrewd Magistrate") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "UW"
    typeLine = "Legendary Creature — Human Advisor"
    power = 1
    toughness = 3
    oracleText = "Skulk (This creature can't be blocked by creatures with greater power.)\n" +
        "Whenever Gregor, Shrewd Magistrate deals combat damage to a player, draw cards equal to its power."

    keywords(Keyword.SKULK)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(DynamicAmounts.powerOf(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "21"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88818c8b-dfd8-4aa6-b7bb-1c8e67d01c48.jpg?1783915138"
    }
}
