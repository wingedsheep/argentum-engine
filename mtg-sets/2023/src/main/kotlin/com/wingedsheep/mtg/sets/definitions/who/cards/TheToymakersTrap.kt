package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheToymakersTrap = card("The Toymaker's Trap") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, secretly choose a number between 1 and 5 that hasn't been " +
        "chosen. If you do, an opponent guesses which number you chose, then you reveal the number you " +
        "chose. If they guessed wrong, they lose life equal to the number they guessed and you draw a " +
        "card. If they guessed right, sacrifice this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ChooseOpponent() then Effects.SecretNumbers(
            minValue = 1, maxValue = DynamicAmounts.fixed(5),
            participants = listOf(Player.You, Player.ChosenOpponent),
            guessUnusedNumber = true,
            matchedEffect = Effects.SacrificeTarget(EffectTarget.Self),
            unmatchedEffect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.PlayerRef(Player.ChosenOpponent)) then Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Eric Wilkerson"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/381de078-6eac-462c-b6d9-095779279d42.jpg?1783914656"
        ruling("2023-10-13", "If The Toymaker's Trap leaves the battlefield and later returns to the battlefield, it has no memory of which numbers were chosen for its effect before. The same is true if you control a second copy of it.")
        ruling("2023-10-13", "To secretly choose a number, write a number from 1 to 5 down without showing it to anyone else.")
    }
}
