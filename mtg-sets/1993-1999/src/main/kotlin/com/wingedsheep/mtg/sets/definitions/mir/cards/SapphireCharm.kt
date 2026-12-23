package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SapphireCharm = card("Sapphire Charm") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Target player draws a card at the beginning of the next turn's upkeep.\n" +
        "• Target creature gains flying until end of turn.\n" +
        "• Target creature an opponent controls phases out. (While it's phased out, it's treated as though " +
        "it doesn't exist. It phases in before its controller untaps during their next untap step.)"

    spell {
        modal(chooseCount = 1) {
            mode("Target player draws a card at the beginning of the next turn's upkeep") {
                val player = target(Targets.Player)
                effect = Effects.CreateDelayedTrigger(
                    step = Step.UPKEEP,
                    timing = DelayedTriggerTiming.NEXT_TURN,
                    effect = Effects.DrawCards(1, player)
                )
            }
            mode("Target creature gains flying until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.FLYING, creature)
            }
            mode("Target creature an opponent controls phases out") {
                val creature = target(TargetFilter.CreatureOpponentControls)
                effect = Effects.PhaseOut(creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "89"
        artist = "Steve Luke"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/2944e5df-eef9-42be-a591-5ac15e306ad8.jpg?1783947102"
    }
}
