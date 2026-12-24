package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OutOfTheTombs = card("Out of the Tombs") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, put two eon counters on this enchantment, then mill cards equal " +
        "to the number of eon counters on it.\n" +
        "If you would draw a card while your library has no cards in it, instead return a creature card " +
        "from your graveyard to the battlefield. If you can't, you lose the game."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.EON, 2, EffectTarget.Self) then
            Patterns.Library.mill(DynamicAmounts.countersOnSelf(CounterType.EON))
    }

    replacementEffect(
        ReplaceDrawWith(
            restrictions = listOf(Conditions.CompareAmounts(DynamicAmounts.count(Player.You, Zone.LIBRARY), ComparisonOperator.EQ, 0)),
            replacementEffect = Effects.If(
                Conditions.GraveyardContains(GameObjectFilter.Creature),
                Effects.Pipeline {
                    val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
                    val chosen = chooseExactly(1, creatures, prompt = "Return a creature from your graveyard")
                    move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
                },
                Effects.LoseGame()
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68e8f389-9323-49b8-84c9-f79c2c231eb0.jpg?1783920916"
        ruling("2022-10-07", "If an effect instructs a player to draw multiple cards, each of those cards are drawn independently, and Out of the Tombs's second ability will apply to each one if appropriate.")
    }
}
