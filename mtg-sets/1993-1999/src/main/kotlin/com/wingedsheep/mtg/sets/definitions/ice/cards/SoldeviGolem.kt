package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoldeviGolem = card("Soldevi Golem") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 5
    toughness = 3
    oracleText = "This creature doesn't untap during your untap step.\n" +
        "At the beginning of your upkeep, you may untap target tapped creature an opponent controls. If " +
        "you do, untap this creature."

    flags(AbilityFlag.DOESNT_UNTAP)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = target(TargetFilter(GameObjectFilter.Creature.tapped().opponentControls()))
        effect = Effects.May(Effects.Untap(creature) then Effects.Untap(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "338"
        artist = "Anson Maddocks"
        flavorText = "Slow and steady wins the race."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64d35e88-81d3-4a54-aa79-190615abc616.jpg?1783947455"
        ruling("2004-10-04", "The ability to untap a creature can be used even if the Golem is already untapped.")
    }
}
