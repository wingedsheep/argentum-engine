package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

private fun drawNextUpkeep(): Effect = Effects.CreateDelayedTrigger(
    step = Step.UPKEEP,
    timing = DelayedTriggerTiming.NEXT_TURN,
    effect = Effects.DrawCards(1)
)

/**
 * The delayed draw is printed after the modes but sits inside each one: casting reads modes only off
 * a root modal effect, and exactly one mode is chosen, so the draw happens once whichever it is, and
 * not at all if the mode's target is illegal on resolution.
 */
val ThermalFlux = card("Thermal Flux") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Target nonsnow permanent becomes snow until end of turn.\n" +
        "• Target snow permanent isn't snow until end of turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        modal(chooseCount = 1) {
            mode("Target nonsnow permanent becomes snow until end of turn") {
                val permanent = target(TargetFilter(GameObjectFilter.Permanent.nonsnow()))
                effect = Effects.AddCardType("SNOW", permanent, Duration.EndOfTurn) then drawNextUpkeep()
            }
            mode("Target snow permanent isn't snow until end of turn") {
                val permanent = target(TargetFilter(GameObjectFilter.Permanent.snow()))
                effect = Effects.GrantStaticAbility(
                    RemoveCardType("SNOW", GroupFilter.source()), permanent, Duration.EndOfTurn, gainsAbility = false
                ) then drawNextUpkeep()
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/523ab8a0-906a-43b3-a554-db0d3dcd62d3.jpg?1783943354"
        ruling("2006-07-15", "Thermal Flux adds or removes the supertype snow from a permanent. Adding or removing a supertype doesn’t affect any other types, supertypes, or subtypes that permanent has.")
    }
}
