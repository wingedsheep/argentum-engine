package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GarzaZolPlagueQueen = card("Garza Zol, Plague Queen") {
    manaCost = "{4}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Vampire Noble"
    power = 5
    toughness = 5
    oracleText = "Flying, haste\n" +
        "Whenever a creature dealt damage by Garza Zol this turn dies, put a +1/+1 counter on Garza Zol.\n" +
        "Whenever Garza Zol deals combat damage to a player, you may draw a card."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3570143b-183b-4ae2-8806-3d0c4cd7406e.jpg?1783943323"
    }
}
