package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val BodyCount = card("Body Count") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Spectacle {B} (You may cast this spell for its spectacle cost rather than its mana cost if an " +
        "opponent lost life this turn.)\n" +
        "Draw a card for each creature that died under your control this turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{B}"),
        condition = Conditions.CompareAmounts(DynamicAmounts.opponentsWhoLostLifeThisTurn(), ComparisonOperator.GTE, 1)
    )

    spell {
        effect = Effects.DrawCards(DynamicAmounts.creaturesDiedThisTurn())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Vladimir Krisetskiy"
        flavorText = "\"Your friends stayed quiet, and look what happened to them. You feeling a little more talkative yet?\""
        imageUri = "https://cards.scryfall.io/normal/front/0/2/024bf289-2802-4f11-aebf-9373ffbd9c46.jpg?1783923366"
        ruling("2024-01-12", "Damage dealt to a player causes that player to lose that much life.")
        ruling("2024-01-12", "A card's spectacle cost is the same no matter how much life your opponents lost or how many opponents lost life.")
        ruling("2024-01-12", "Spectacle doesn't change when you can cast the spell. For example, you can't cast a sorcery with spectacle during an opponent's turn unless another effect allows you to do so, even if that player has lost life this turn.")
        ruling("2024-01-12", "Spectacle cares only that an opponent lost life during the turn, not that the opponent's life total is currently lower than it was. For example, if an opponent loses 1 life and then gains 2 life in the same turn, you can cast a spell for its spectacle cost that turn.")
        ruling("2024-01-12", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as a spectacle cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-01-12", "In a multiplayer game, if an opponent loses life and later that turn leaves the game, you can cast a spell for its spectacle cost. (If a player leaves the game during their turn, that turn continues without an active player.)")
    }
}
