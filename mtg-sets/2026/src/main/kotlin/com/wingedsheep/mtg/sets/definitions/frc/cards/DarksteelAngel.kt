package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantReceiveCounters
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DarksteelAngel = card("Darksteel Angel") {
    manaCost = "{9}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying, indestructible\n" +
        "You can't lose the game and your opponents can't win the game.\n" +
        "Creatures you control can't have -1/-1 counters put on them."

    keywords(Keyword.FLYING, Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = GrantCantLoseGame()
    }

    staticAbility {
        ability = GrantCantWinGame()
    }

    staticAbility {
        ability = CantReceiveCounters(GroupFilter.AllCreaturesYouControl, CounterType.MINUS_ONE_MINUS_ONE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Chippy"
        flavorText = "An alloy of curiosity and hope; the caretaker of a gleaming plane of possibility."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c33024e-9473-4d5b-8433-9898380282c4.jpg?1784325693"
        ruling("2026-08-21", "No game effect can cause you to lose the game or cause any opponent to win the game while you control Darksteel Angel. It doesn't matter whether you have 0 or less life, you're forced to draw a card while your library is empty, you have ten or more poison counters, and so on. You keep playing.")
        ruling("2026-08-21", "If you control Darksteel Angel in a Two-Headed Giant game, your team can't lose the game and the opposing team can't win the game.")
        ruling("2026-08-21", "You can concede a game while Darksteel Angel on the battlefield. A concession causes you to leave the game, which then causes you to lose the game. (Once you concede, you no longer control a Darksteel Angel, so its ability can't prevent you from losing the game.)")
        ruling("2026-08-21", "Effects that say the game is a draw, such as that of the card Divine Intervention, are not affected by Darksteel Angel. They'll still work.")
    }
}
