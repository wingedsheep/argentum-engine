package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JourneyToTheLostCity = card("Journey to the Lost City") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, exile the top four cards of your library, then roll a d20.\n" +
        "1—9 | You may put a land card from among those cards onto the battlefield.\n" +
        "10—19 | Create a 2/2 green Wolf creature token, then put a +1/+1 counter on it for each creature " +
        "card among those cards.\n" +
        "20 | Put all permanent cards exiled with this enchantment onto the battlefield, then sacrifice it."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(4), Player.You)), CardDestination.ToZone(Zone.EXILE), linkToSource = true)
            val die = rollDiceResult(sides = 20)
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9))) { move(chooseUpTo(1, exiled, filter = GameObjectFilter.Land), CardDestination.ToZone(Zone.BATTLEFIELD)) }
            ifThen(Conditions.And(Conditions.CompareAmounts(die.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(10)), Conditions.CompareAmounts(die.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)))) {
                        val creatures = filter(exiled, GameObjectFilter.Creature)
                        run(Effects.CreateToken(
                    power = 2, toughness = 2, count = 1,
                    creatureTypes = setOf("Wolf"),
                    colors = setOf(Color.GREEN),
                            imageUri = "https://cards.scryfall.io/normal/front/8/1/81605b8d-cf1d-49dc-aebb-a857d6796a77.jpg?1783922305"
                        ) then Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, creatures.count, CollectionSlot.CreatedTokens.asTarget))
                     }
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(20))) {
                        move(filter(gather(CardSource.FromLinkedExile()), GameObjectFilter.Permanent), CardDestination.ToZone(Zone.BATTLEFIELD), unlinkFromSource = true)
                        run(Effects.SacrificeTarget(EffectTarget.Self))
                     }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "637"
        artist = "Alayna Danner"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b0a5d1d-0aa2-4655-96ce-156eb82d7afa.jpg?1783922525"
    }
}
