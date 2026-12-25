package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HawkeyeAvengingArcher = card("Hawkeye, Avenging Archer") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Archer Hero"
    power = 3
    toughness = 4
    oracleText = "Reach\n" +
        "Whenever a creature an opponent controls dies, if Hawkeye dealt damage to it this turn, draw a " +
        "card.\n" +
        "{T}: Hawkeye deals 1 damage to any target."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls().wasDealtDamageBySourceThisTurn()).dies()
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Darius Zablockis"
        flavorText = "\"If I miss, it means I've been fooling myself this whole time. So I don't.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f394a6f-3649-4464-939b-c183b2b01768.jpg?1783903269"
    }
}
