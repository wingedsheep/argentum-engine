package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val RitesOfInitiation = card("Rites of Initiation") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Discard any number of cards at random. Creatures you control get +1/+0 until end of turn for each " +
        "card discarded this way."

    spell {
        effect = Effects.ChooseNumberThen(
            maxValue = DynamicAmounts.count(Player.You, Zone.HAND),
            prompt = "How many cards will you discard at random?",
            then = Effects.Pipeline {
                val hand = gather(Zone.HAND, Player.You)
                val selected = chooseRandom(DynamicAmounts.xValue(), from = hand)
                discard(selected)
                run(Patterns.Group.modifyStatsForAll(
                    power = selected.count,
                    toughness = DynamicAmounts.fixed(0),
                    filter = GroupFilter.AllCreaturesYouControl
                ))
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "217"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f2fc246-2e95-456f-aa4e-97768c4f4bb4.jpg?1783945225"
    }
}
