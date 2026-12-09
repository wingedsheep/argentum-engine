package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Soul Snuffers
 * {2}{B}{B}
 * Creature — Elemental Shaman
 * 3/3
 * When this creature enters, put a -1/-1 counter on each creature.
 */
val SoulSnuffers = card("Soul Snuffers") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental Shaman"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, put a -1/-1 counter on each creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            filter = GroupFilter.AllCreatures,
            effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Izzy"
        flavorText = "They once sought to unite with the flame of transcendence. " +
            "Now they seek only to extinguish the lights of others."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06194432-d208-4e3e-8384-eceba58cfd63.jpg"
    }
}
