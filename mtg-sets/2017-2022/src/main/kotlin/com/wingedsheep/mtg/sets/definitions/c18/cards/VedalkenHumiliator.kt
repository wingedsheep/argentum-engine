package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VedalkenHumiliator = card("Vedalken Humiliator") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 3
    toughness = 4
    oracleText = "Metalcraft — Whenever this creature attacks, if you control three or more artifacts, creatures " +
        "your opponents control lose all abilities and have base power and toughness 1/1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesOpponentsControl,
            Effects.RemoveAllAbilities(EffectTarget.IterationEntity) then
                Effects.SetBasePowerAndToughness(1, 1, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Jehan Choo"
        flavorText = "\"And who will stop me? You?\""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/039dff9a-881f-4a3d-8680-7f560ef0ea7e.jpg?1783934341"
        ruling("2018-07-13", "Any power- or toughness-modifying effects (those that give +N/+N, for example) and counters will apply to the creature's new base power and toughness, even if they started to apply before Vedalken Humiliator's ability resolved.")
        ruling("2018-07-13", "If you don't control three artifacts as Vedalken Humiliator's ability resolves, it has no effect. If you do, the effect continues to apply even if you lose control of Vedalken Humiliator or your artifacts later in the turn.")
        ruling("2018-07-13", "Vedalken Humiliator's ability overwrites all previous effects that set an affected creature's base power and toughness to specific values. Any power- or toughness-setting effects that start to apply to a creature after the ability resolves will overwrite this effect.")
        ruling("2018-07-13", "Vedalken Humiliator's ability affects only creatures your opponents control at the time it resolves. Creatures they begin to control later in the turn won't lose power, toughness, or abilities.")
        ruling("2018-07-13", "All creatures your opponents control are affected by Vedalken Humiliator's ability, not just those controlled by the player it's attacking.")
    }
}
