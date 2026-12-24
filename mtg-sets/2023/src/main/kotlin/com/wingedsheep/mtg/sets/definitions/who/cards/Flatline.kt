package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Flatline = card("Flatline") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Creatures your opponents control have base power and toughness 0/1 until end of turn."

    spell {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.opponentControls()), Effects.SetBasePowerAndToughness(0, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Filipe Pagliuso"
        flavorText = "\"We've found the missing people—they're in the walls!\"\n—The Twelfth Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/baea4cd3-cc62-4138-ac2e-5c96c70bbcce.jpg?1783914670"
        ruling("2023-10-13", "Flatline affects only creatures your opponents control at the time it resolves. Creatures they begin to control later in the turn won't change power and toughness.")
        ruling("2023-10-13", "Flatline overwrites any effects that set a creature's power and toughness. Any existing effects or counters that raise, lower, or switch a creature's power and/or toughness continue to apply to the creature's newly-set power and toughness.")
    }
}
