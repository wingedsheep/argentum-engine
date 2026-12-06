package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Abyssal Persecutor
 * {2}{B}{B}
 * Creature — Demon
 * 6/6
 * Flying, trample
 * You can't win the game and your opponents can't lose the game.
 *
 * Platinum Angel pointed the other way: the same two statics with their scopes swapped. An
 * opponent at 0 or less life stays in the game while the Persecutor is on the battlefield, and
 * loses to the state-based action as soon as it leaves.
 */
val AbyssalPersecutor = card("Abyssal Persecutor") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 6
    toughness = 6
    oracleText = "Flying, trample\nYou can't win the game and your opponents can't lose the game."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    staticAbility {
        ability = GrantCantWinGame(affected = Player.You)
    }
    staticAbility {
        ability = GrantCantLoseGame(affected = Player.EachOpponent)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "47"
        artist = "Chippy"
        flavorText = "His slaves crave death more than they desire freedom. He denies them both."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/aee68b52-6377-419b-b772-2af1e57cbe5d.jpg?1783942058"
    }
}
