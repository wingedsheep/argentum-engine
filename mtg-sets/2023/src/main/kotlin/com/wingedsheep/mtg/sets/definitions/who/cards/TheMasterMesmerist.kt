package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheMasterMesmerist = card("The Master, Mesmerist") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Time Lord Rogue"
    power = 3
    toughness = 3
    oracleText = "{T}: Target creature an opponent controls with power less than or equal to The Master's power " +
        "gains skulk until end of turn. Goad it. (A creature with skulk can't be blocked by creatures with " +
        "greater power.)\n" +
        "Whenever a creature with skulk deals combat damage to one of your opponents, put a +1/+1 counter " +
        "on The Master and draw a card."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter(GameObjectFilter.Creature.opponentControls().powerAtMostEntity(EffectTarget.Self)))
        effect = Effects.GrantKeyword(Keyword.SKULK, t) then Effects.Goad(t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withKeyword(Keyword.SKULK)).dealsCombatDamage(Recipient.Opponent)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "145"
        artist = "Erion Makuo"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/772306d4-63d1-4d90-8c1b-4e4d6edb9aab.jpg?1783914628"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
    }
}
