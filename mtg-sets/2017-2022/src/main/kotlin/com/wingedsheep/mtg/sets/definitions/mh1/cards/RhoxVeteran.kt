package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RhoxVeteran = card("Rhox Veteran") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Rhino Soldier"
    power = 2
    toughness = 4
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end of turn.)\n" +
        "Whenever this creature attacks, tap target creature an opponent controls."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Milivoj Ćeran"
        flavorText = "\"Battle is all about where you stand. Never stand in my way.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6384e266-d0dc-4af1-b3ab-ecaf9be2553c.jpg?1783933158"
    }
}
