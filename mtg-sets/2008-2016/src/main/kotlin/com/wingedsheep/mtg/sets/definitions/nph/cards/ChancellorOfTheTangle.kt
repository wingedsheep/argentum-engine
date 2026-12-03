package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.revealFromOpeningHand
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chancellor of the Tangle — New Phyrexia #106
 * {4}{G}{G}{G} · Creature — Phyrexian Beast · 6/7
 *
 * Unlike the upkeep Chancellors, "your first main phase of the game" belongs to the revealer:
 * `fireOnPlayer = You` (the revealing player) holds the one-shot delayed trigger through an
 * opponent's first turn and fires it at the revealer's first precombat main phase. The {G} is
 * ordinary mana, lost as that phase ends.
 */
val ChancellorOfTheTangle = card("Chancellor of the Tangle") {
    manaCost = "{4}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Beast"
    power = 6
    toughness = 7
    oracleText = "You may reveal this card from your opening hand. If you do, at the beginning of your " +
        "first main phase of the game, add {G}.\n" +
        "Reach, vigilance"

    revealFromOpeningHand(
        Effects.CreateDelayedTrigger(
            step = Step.PRECOMBAT_MAIN,
            fireOnPlayer = EffectTarget.PlayerRef(Player.You),
            effect = Effects.AddMana(Color.GREEN)
        )
    )

    keywords(Keyword.REACH, Keyword.VIGILANCE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d129aa8-b637-451e-8123-5221e08cc2cc.jpg?1783941303"
        ruling(
            "2021-03-19",
            "A player's \"opening hand\" is the hand of cards the player has after all players have taken " +
                "mulligans. If players have any cards in hand that allow actions to be taken with them from a " +
                "player's opening hand, the starting player takes all such actions first in any order, followed " +
                "by each other player in turn order. Then the first turn begins."
        )
    }
}
