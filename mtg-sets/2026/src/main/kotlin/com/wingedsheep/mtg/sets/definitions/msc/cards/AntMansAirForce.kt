package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AntMansAirForce = card("Ant-Man's Air Force") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 1
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Whenever this creature attacks, up to one target creature gets -1/-0 until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.ModifyStats(-1, 0, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "759"
        artist = "Ioannis Fiore"
        flavorText = "\"Cavalry incoming! Swat them if you dare!\"\n—Ant-Man, Hank Pym"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a94723d0-2137-41f6-87a1-6a33e1d50d1b.jpg?1785842430"
    }
}
