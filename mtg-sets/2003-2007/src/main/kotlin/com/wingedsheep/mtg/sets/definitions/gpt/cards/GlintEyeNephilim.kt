package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GlintEyeNephilim = card("Glint-Eye Nephilim") {
    manaCost = "{U}{B}{R}{G}"
    colorIdentity = "UBRG"
    typeLine = "Creature — Nephilim"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals combat damage to a player, draw that many cards.\n" +
        "{1}, Discard a card: This creature gets +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(DynamicAmounts.triggerDamageAmount())
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.DiscardCard)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Mark Zug"
        flavorText = "When it awoke, it shook the plane with the thunder of its craving."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08fc68fa-d6cf-4f6d-8f44-4d62c9cdd5c3.jpg?1783943479"
    }
}
