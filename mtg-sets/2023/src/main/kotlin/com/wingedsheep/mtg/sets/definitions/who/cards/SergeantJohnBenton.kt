package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SergeantJohnBenton = card("Sergeant John Benton") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Soldier"
    power = 2
    toughness = 4
    oracleText = "Trample, haste\n" +
        "Share Intelligence — Whenever Sergeant John Benton deals combat damage to a player, you and that " +
        "player each draw that many cards."

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(DynamicAmounts.triggerDamageAmount()) then Effects.DrawCards(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157"
        artist = "Wei Guan"
        flavorText = "\"Anyway, nothing to do with you surprises me anymore, Doctor.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01f40e07-f565-4b9e-87a5-5b28b4e9fb0b.jpg?1783914623"
    }
}
