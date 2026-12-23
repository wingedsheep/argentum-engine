package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DivinerSpirit = card("Diviner Spirit") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 4
    oracleText = "Whenever this creature deals combat damage to a player, you and that player each draw that many " +
        "cards."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val damage = DynamicAmounts.triggerDamageAmount()
        effect = Effects.DrawCards(damage) then
            Effects.DrawCards(damage, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Yeong-Hao Han"
        flavorText = "Sentience is its natural habitat."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/638d9c6b-d373-4b6d-afd6-7e8234e8f0a5.jpg?1783939684"
        ruling("2013-10-17", "If Diviner Spirit deals combat damage to its controller (perhaps because damage was redirected), that player will draw twice that number of cards.")
    }
}
