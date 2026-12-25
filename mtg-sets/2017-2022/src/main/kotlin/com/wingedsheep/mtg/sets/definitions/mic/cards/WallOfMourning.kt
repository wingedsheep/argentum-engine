package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val WallOfMourning = card("Wall of Mourning") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 4
    oracleText = "Defender\n" +
        "When this creature enters, exile a card from the top of your library face down for each opponent " +
        "you have.\n" +
        "Coven — At the beginning of your end step, if you control three or more creatures with different " +
        "powers, put a card exiled with this creature into its owner's hand."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(
                CardSource.TopOfLibrary(DynamicAmounts.playerCount(Player.EachOpponent)),
                lookAudience = LookAudience.None
            )
            exile(cards, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
        }
    }

    val coven = Conditions.CompareAmounts(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).distinctValues(CardNumericProperty.POWER),
        ComparisonOperator.GTE,
        3
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = coven
        effect = Effects.Pipeline {
            val card = chooseRandom(1, gather(CardSource.FromLinkedExile()))
            move(card, CardDestination.ToZone(Zone.HAND), unlinkFromSource = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Kasia 'Kafis' Zielińska"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98692a19-c9d4-48bf-9315-d88c44136f8b.jpg?1783925382"
        ruling("2021-09-24", "You don't get to look at the cards exiled with Wall of Mourning. If there are more than one, you choose which one to put back into your hand at random without looking at them. This is true even if you knew what one or more cards from the top of your library were before exiling them.")
    }
}
