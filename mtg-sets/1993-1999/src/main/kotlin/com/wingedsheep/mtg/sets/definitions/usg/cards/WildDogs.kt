package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val WildDogs = card("Wild Dogs") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dog"
    power = 2
    toughness = 1
    oracleText = "At the beginning of your upkeep, if a player has more life than each other player, the player " +
        "with the most life gains control of this creature.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.countPlayersWith(Player.Each, Conditions.PlayerHasMostLife(Player.You)),
            ComparisonOperator.EQ,
            1
        )
        effect = Effects.GainControlByMostLife()
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "284"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c7811e2-8bff-44a9-96bf-8e302c3cade9.jpg?1783946308"
        ruling("2022-12-08", "Wild Dogs’s first ability will check life totals as your upkeep begins, before any player has the opportunity to take any actions. If no one player has more life than all other players at that time (i.e., if two or more players are tied for the most life), the ability won’t trigger at all. If the ability does trigger, it will check again as it tries to resolve. If no player has more life than all others by that point, the ability won’t have any effect. The player who had the most life as the ability triggered doesn’t have to be the same player as the one who has the most life as the ability resolves.")
    }
}
