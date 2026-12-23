package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Suffocation = card("Suffocation") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Cast this spell only if you were dealt damage this turn by a red instant or sorcery spell.\n" +
        "Suffocation deals 4 damage to the controller of the last red instant or sorcery spell that dealt " +
        "damage to you this turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    val spells = GameObjectFilter.InstantOrSorcery.withColor(Color.RED)

    spell {
        castOnlyIf(Conditions.PlayerWasDealtDamageThisTurnBy(spells))
        effect = Effects.DealDamage(4, EffectTarget.LastDamageSourceController(spells)) then
            Effects.CreateDelayedTrigger(
                step = Step.UPKEEP,
                timing = DelayedTriggerTiming.NEXT_TURN,
                effect = Effects.DrawCards(1),
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d22104df-8147-45fd-897a-f99a815be062.jpg?1783947192"
        ruling("2004-10-04", "It means “red instant or red sorcery” not “red instant or any sorcery”.")
    }
}
