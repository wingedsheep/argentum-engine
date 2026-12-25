package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.teamwork
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val HeroicTeamwork = card("Heroic Teamwork") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Teamwork 3 (As an additional cost to cast this spell, you may tap any number of creatures you " +
        "control with total power 3 or more.)\n" +
        "One or two target creatures each get +2/+1 until end of turn. If this spell was cast using " +
        "teamwork, draw a card."

    teamwork(3)

    spell {
        target = TargetObject(filter = TargetFilter.Creature, count = 2, minCount = 1)
        effect = Effects.ForEachTarget(Effects.ModifyStats(2, 1, EffectTarget.ContextTarget(0))) then
            Effects.If(Conditions.TeamworkWasPaid, Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "597"
        artist = "Bachzim"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/8705e5a4-8a62-40fa-a649-270557c382ce.jpg?1783903083"
    }
}
