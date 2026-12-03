package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Phyrexian Swarmlord — New Phyrexia #119 (earliest printing)
 * {4}{G}{G} · Creature — Phyrexian Insect Horror · 4/4
 *
 * Infect
 * At the beginning of your upkeep, create a 1/1 green Phyrexian Insect creature token with
 * infect for each poison counter your opponents have.
 *
 * The token count is the poison-counter total across every opponent ([Player.EachOpponent]
 * sums in multiplayer), read as the trigger resolves.
 */
val PhyrexianSwarmlord = card("Phyrexian Swarmlord") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Insect Horror"
    power = 4
    toughness = 4
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "At the beginning of your upkeep, create a 1/1 green Phyrexian Insect creature token with infect for each poison counter your opponents have."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            count = DynamicAmounts.playerCounterCount(CounterType.POISON, Player.EachOpponent),
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Phyrexian", "Insect"),
            keywords = setOf(Keyword.INFECT),
            imageUri = "https://cards.scryfall.io/normal/front/5/a/5a90e8ab-5a76-4834-9cd6-186af939ea41.jpg?1783918174"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a91dea7-9792-4714-82b0-ba2c06cef304.jpg?1783941300"
    }
}
