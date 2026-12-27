package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AppaAangSCompanion = card("Appa, Aang's Companion") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Bison Ally"
    power = 2
    toughness = 4
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Whenever Appa attacks, another target attacking creature without flying gains flying until end of " +
        "turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.attacking().withoutKeyword(Keyword.FLYING)).other())
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "214"
        artist = "Kieran Yanner"
        flavorText = "A sky bison is a companion for life."
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c5ae0d3-26e4-4d10-85ae-0578cf90eead.jpg?1783904788"
    }
}
