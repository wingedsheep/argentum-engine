package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeanceBoard = card("Séance Board") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Morbid — At the beginning of each end step, if a creature died this turn, put a soul counter on " +
        "this artifact.\n" +
        "{T}: Add X mana of any one color, where X is the number of soul counters on this artifact. Spend " +
        "this mana only to cast instant, sorcery, Demon, and Spirit spells."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CreatureDiedThisTurn
        effect = Effects.AddCounters(CounterType.SOUL, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(
            DynamicAmounts.countersOnSelf(CounterType.SOUL),
            ManaRestriction.AnyOf(listOf(
                ManaRestriction.InstantOrSorceryOnly,
                ManaRestriction.SubtypeSpellsOnly(setOf("Demon", "Spirit"))
            ))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Robin Olausson"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65a6c25f-860e-401f-ac01-d16e4327248d.jpg?1783909652"
        ruling("2024-09-20", "If no creatures have died in a turn by the time that turn's end step begins, Séance Board's first ability won't trigger at all. Causing a creature to die during the end step won't cause the ability to trigger.")
        ruling("2024-09-20", "If a spell has {X} in its mana cost, use the value chosen for X when determining that spell's mana value.")
    }
}
