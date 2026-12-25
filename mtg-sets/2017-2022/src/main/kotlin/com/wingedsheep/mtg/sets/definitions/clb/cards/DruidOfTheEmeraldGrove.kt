package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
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
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val DruidOfTheEmeraldGrove = card("Druid of the Emerald Grove") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dwarf Druid"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, search your library for up to two basic land cards and reveal them, " +
        "then roll a d20.\n" +
        "9 or less | Put those cards into your hand, then shuffle.\n" +
        "10—19 | Put one of those cards onto the battlefield tapped and the other into your hand, then " +
        "shuffle.\n" +
        "20+ | Put those cards onto the battlefield tapped, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You), search = true)
            val found = chooseUpTo(2, library, filter = GameObjectFilter.BasicLand)
            run(Effects.EmitLibrarySearched())
            reveal(found)
            val die = rollDiceResult(sides = 20)
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9))) { toHand(found) }
            ifThen(Conditions.All(Conditions.CompareAmounts(die.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(10)), Conditions.CompareAmounts(die.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)))) {
                        val (one, other) = chooseExactlySplit(1, found)
                        move(one, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
                    toHand(other)
                     }
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(20))) { move(found, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped)) }
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "226"
        artist = "Edgar Sánchez Hidalgo"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a270d07-29da-4c31-ae6a-5f60c162f508.jpg?1783922716"
    }
}
