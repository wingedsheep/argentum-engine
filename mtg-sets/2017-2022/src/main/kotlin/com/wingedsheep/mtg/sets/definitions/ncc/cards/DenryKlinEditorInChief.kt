package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DenryKlinEditorInChief = card("Denry Klin, Editor in Chief") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Cat Advisor"
    power = 2
    toughness = 2
    oracleText = "Denry Klin enters with your choice of a +1/+1, first strike, or vigilance counter on it.\n" +
        "Whenever a nontoken creature you control enters, if Denry Klin has counters on it, put the same " +
        "number of each kind of counter on that creature."

    replacementEffect(EntersWithChoice(
        choiceType = ChoiceType.MODE,
        modeOptions = listOf(
            ModeOption("plus", "+1/+1 counter"),
            ModeOption("strike", "First strike counter"),
            ModeOption("vigilance", "Vigilance counter")
        )
    ))

    replacementEffect(EntersWithCounters(
        CounterType.PLUS_ONE_PLUS_ONE, 1, selfOnly = true, condition = SourceChosenModeIs("plus")
    ))

    replacementEffect(EntersWithCounters(
        CounterType.FIRST_STRIKE, 1, selfOnly = true, condition = SourceChosenModeIs("strike")
    ))

    replacementEffect(EntersWithCounters(
        CounterType.VIGILANCE, 1, selfOnly = true, condition = SourceChosenModeIs("vigilance")
    ))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().nontoken()).enters()
        interveningIf = Conditions.SourceHasCounter(null)
        effect = Effects.CopyCounters(EffectTarget.Self, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Aaron J. Riley"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac40ca08-50e6-46e6-9d50-c4e84325620d.jpg?1783923350"
        ruling("2022-04-29", "Denry Klin, Editor in Chief was printed with a nonstandard wording, and its Oracle text has been updated for consistency. Specifically, its last ability now says \"Whenever a nontoken creature enters the battlefield under your control, if Denry has counters on it, put the same number of each kind of counter on that creature.\" This is not a functional change.")
    }
}
