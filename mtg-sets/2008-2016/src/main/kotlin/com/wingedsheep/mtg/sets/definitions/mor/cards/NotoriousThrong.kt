package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Notorious Throng
 * {3}{U}
 * Kindred Sorcery — Rogue
 * Prowl {5}{U} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)
 * Create X 1/1 black Faerie Rogue creature tokens with flying, where X is the damage dealt to your
 * opponents this turn. If this spell's prowl cost was paid, take an extra turn after this one.
 *
 * X sums damage from every source to every opponent this turn — including opponents who have since
 * left the game (2008-04-01 ruling), which `TurnTracker.DAMAGE_RECEIVED` over `EachOpponent` counts.
 */
val NotoriousThrong = card("Notorious Throng") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Kindred Sorcery — Rogue"
    oracleText = "Prowl {5}{U} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)\n" +
        "Create X 1/1 black Faerie Rogue creature tokens with flying, where X is the damage dealt to your opponents this turn. " +
        "If this spell's prowl cost was paid, take an extra turn after this one."

    keywordAbility(KeywordAbility.prowl("{5}{U}"))

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent),
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Faerie", "Rogue"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/1/6/1666cae8-8750-4091-8e45-259e76268db9.jpg?1783942773",
        ) then Effects.If(Conditions.ProwlCostWasPaid, then = Effects.TakeExtraTurn())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Thomas Denmark"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f4b5890-21d3-4eb9-a959-645dd389dde6.jpg?1783942797"
        ruling("2024-06-07", "This cards was originally printed with the \"tribal\" card type. That card type has been replaced with \"kindred\". This change does not affect the gameplay function of this card.")
        ruling("2008-04-01", "To determine the value of X, this spell looks back over the course of the turn and counts all damage dealt by all sources to players who are currently your opponents, as well as damage dealt by all sources to players who were your opponents at the time they left the game.")
    }
}
