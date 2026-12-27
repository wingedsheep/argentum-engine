package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathOfAThousandStings = card("Death of a Thousand Stings") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Arcane"
    oracleText = "Target player loses 1 life and you gain 1 life.\n" +
        "At the beginning of your upkeep, if you have more cards in hand than each opponent, you may return this card from your graveyard to your hand."

    spell {
        val t = target(Targets.Player)
        effect = Effects.LoseLife(1, t) then Effects.GainLife(1)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.cardsInYourHand(), ComparisonOperator.GT,
            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent)
        )
        optional = true
        effect = Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a31ca907-a274-436e-8433-7f11b0303f75.jpg?1783944157"
    }
}
