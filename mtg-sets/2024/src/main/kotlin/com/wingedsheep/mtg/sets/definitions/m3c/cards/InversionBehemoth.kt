package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val InversionBehemoth = card("Inversion Behemoth") {
    manaCost = "{2}{C}{C}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 2
    toughness = 9
    oracleText = "At the beginning of combat on your turn, switch the power and toughness of each of any number of " +
        "target creatures until end of turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        target = TargetObject(filter = TargetFilter.Creature, unlimited = true, minCount = 0)
        effect = Effects.ForEachTarget(Effects.SwitchPowerToughness(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Raph Lomotan"
        flavorText = "In its presence, up becomes down, life becomes death, and the end becomes the beginning."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77a5ca5d-a377-4ee4-8e72-5a6b60c67521.jpg?1783911428"
        ruling("2024-06-07", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you switch a 2/4 creature's power and toughness and then give it +2/+0 later in the turn, it's a 4/4 creature, not a 6/2 creature.")
        ruling("2024-06-07", "Because damage remains marked on a creature until the cleanup step or an effect removes that damage, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
    }
}
