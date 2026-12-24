package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MsMarvelElasticAlly = card("Ms. Marvel, Elastic Ally") {
    manaCost = "{2}{G/W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Mutant Inhuman Hero"
    power = 2
    toughness = 2
    oracleText = "Reach\n" +
        "When Ms. Marvel enters, target creature gets +2/+0 until end of turn.\n" +
        "Whenever a creature you control with power greater than its base power deals combat damage to a " +
        "player, draw a card. This ability triggers only once each turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 0, t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().powerGreaterThanBase()).dealsCombatDamage(Recipient.AnyPlayer)
        oncePerTurn = true
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "744"
        artist = "Ben Harvey"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf9ce355-f472-4f0f-8d8e-96df363e1b02.jpg?1783903031"
    }
}
