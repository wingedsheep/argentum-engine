package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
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
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val BoreasCharger = card("Boreas Charger") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Pegasus"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature leaves the battlefield, choose an opponent who controls more lands than you. " +
        "Search your library for a number of Plains cards equal to the difference, reveal those cards, put " +
        "one of them onto the battlefield tapped and the rest into your hand, then shuffle."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Pipeline {
            val you = DynamicAmounts.landsYouControl()
            val opponent = selectTarget(
                TargetOpponent(restriction = Conditions.CompareAmounts(
                    DynamicAmounts.battlefield(Player.Candidate, GameObjectFilter.Land).count(), ComparisonOperator.GT, you,
                )),
                nonTargeting = true,
                prompt = "Choose an opponent who controls more lands than you",
            )
            ifNotEmpty(opponent) {
                val count = DynamicAmount.Subtract(
                    DynamicAmounts.battlefield(opponent.asPlayers, GameObjectFilter.Land).count(), you,
                )
                val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You), search = true)
                val found = chooseUpTo(
                    count, from = library, filter = GameObjectFilter.Any.withSubtype("Plains"),
                    prompt = "Search your library for Plains cards",
                )
                reveal(found)
                val (land, rest) = chooseExactlySplit(1, found, prompt = "Choose a Plains to put onto the battlefield tapped")
                move(land, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
                toHand(rest)
                run(Effects.ShuffleLibrary())
                run(Effects.EmitLibrarySearched())
            } orElse {
                // With nobody ahead on lands you still search and shuffle, for up to zero cards.
                gather(CardSource.FromZone(Zone.LIBRARY, Player.You), search = true)
                run(Effects.ShuffleLibrary())
                run(Effects.EmitLibrarySearched())
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Christine Choi"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5cd3b85b-7d8d-402e-829a-6080fd4eb7a1.jpg?1783934345"
        ruling("2018-07-13", "You can find fewer Plains cards than the difference, perhaps because you don't have that many Plains cards left in your library.")
        ruling("2018-07-13", "If no opponent controls more lands than you, you'll search your library and shuffle it, but you won't be able to find any Plains cards.")
    }
}
