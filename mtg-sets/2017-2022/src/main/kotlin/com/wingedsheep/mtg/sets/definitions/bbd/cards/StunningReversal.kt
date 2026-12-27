package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.ReplaceGameLossWith
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StunningReversal = card("Stunning Reversal") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "The next time you would lose the game this turn, instead draw seven cards and your life total becomes 1.\n" +
        "Exile Stunning Reversal."

    spell {
        effect = Effects.GrantReplacementEffect(
            ReplaceGameLossWith(Effects.DrawCards(7) then Effects.SetLifeTotal(1)),
            duration = Duration.NextUse("you would lose the game")
        ) then Effects.Exile(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "51"
        artist = "Zoltan Boros"
        flavorText = "The line between victory and defeat can be as slim as a razor's edge."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6714197d-7420-43a1-8b08-4e1fd6355b54.jpg?1783934859"
        ruling("2018-06-08", "While the replacement effect it creates lasts until end of turn (or until the event it replaces), Stunning Reversal is exiled as it resolves.")
        ruling("2018-06-08", "For your life total to become 1, you gain or lose the appropriate amount of life. For example, if your life total is 4 when Stunning Reversal’s effect applies, it will cause you to lose 3 life; alternatively, if your life total is -5 when it applies, it will cause you to gain 6 life. Other cards that interact with life gain or life loss will interact with this effect accordingly.")
        ruling("2018-06-08", "Stunning Reversal’s effect does nothing if you concede the game. A player who concedes leaves the game.")
        ruling("2018-06-08", "Stunning Reversal’s effect applies any time you would lose the game, even if you’re not losing due to your life total being 0 or less.")
        ruling("2018-06-08", "If an effect says that an opponent wins the game, Stunning Reversal’s effect doesn’t apply.")
        ruling("2018-06-08", "If an effect says you can’t lose the game, Stunning Reversal’s effect can’t apply.")
        ruling("2018-06-08", "If each player would lose the game at the same time, but Stunning Reversal’s effect applies to you losing the game, you win the game as soon as everyone else has lost the game. This is true even if you’d lose the game immediately afterwards, perhaps because you don’t have seven cards in your library to draw or because you couldn’t gain life to raise your life total to 1.")
        ruling("2018-06-08", "In a Two-Headed Giant game, if a rule or effect says that your team or your teammate loses the game, your team won’t lose the game, but only you draw seven cards and only you gain or lose life to make your team’s life total become 1.")
        ruling("2018-06-08", "If you have fewer than seven cards in your library, you’ll lose the game immediately after applying Stunning Reversal’s replacement effect.")
    }
}
