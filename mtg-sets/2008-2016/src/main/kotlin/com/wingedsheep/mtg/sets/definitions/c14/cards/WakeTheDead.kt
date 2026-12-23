package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WakeTheDead = card("Wake the Dead") {
    manaCost = "{X}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat on an opponent's turn.\n" +
        "Return X target creature cards from your graveyard to the battlefield. Sacrifice those creatures " +
        "at the beginning of the next end step."

    spell {
        castOnlyDuring(Phase.COMBAT)
        castOnlyIf(Conditions.IsOpponentsTurn)
        targets(TargetFilter.CreatureInYourGraveyard, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(returned) {
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    carry = listOf(returned),
                    effect = Effects.ForEachInCollection(returned, Effects.SacrificeTarget(EffectTarget.IterationEntity)),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/842fb0f2-8a03-4b43-be41-dbc5b6509269.jpg?1783938867"
        ruling("2014-11-07", "The delayed triggered ability that makes you sacrifice the creatures will trigger only once. If you don’t sacrifice one or more of those creatures at that time (perhaps because another player gained control of them), the ability won’t try to make you sacrifice them on future turns.")
    }
}
