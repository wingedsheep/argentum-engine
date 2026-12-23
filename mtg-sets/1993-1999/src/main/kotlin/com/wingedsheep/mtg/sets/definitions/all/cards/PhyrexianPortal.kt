package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.references.Player

val PhyrexianPortal = card("Phyrexian Portal") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}: If your library has ten or more cards in it, target opponent looks at the top ten cards of " +
        "your library and separates them into two face-down piles. Exile one of those piles. Search the " +
        "other pile for a card, put it into your hand, then shuffle the rest of that pile into your library."

    activatedAbility {
        cost = Costs.Mana("{3}")
        target(Targets.Opponent)
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.count(Player.You, Zone.LIBRARY), ComparisonOperator.GTE, 10
            ),
            then = Effects.Pipeline {
                val cards = gather(CardSource.TopOfLibrary(10), lookAudience = LookAudience.None)
                val (first, second) = chooseAnyNumberSplit(
                    cards, chooser = Chooser.TargetPlayer, alwaysPrompt = true,
                    selectedLabel = "Pile 1", remainderLabel = "Pile 2",
                    prompt = "Separate these cards into two face-down piles."
                )
                val (removed, kept) = choosePile(first, second, faceDown = true, prompt = "Choose a pile to exile.")
                exile(removed)
                val found = chooseExactly(1, from = kept, prompt = "Choose a card to put into your hand.")
                toHand(found)
                run(Effects.ShuffleLibrary())
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74f77387-1239-4ad2-b59f-d13e317477ba.jpg?1783947161"
        ruling("2004-10-04", "The two piles don’t have to have the same number of cards in them. One of the piles may have zero cards.")
    }
}
