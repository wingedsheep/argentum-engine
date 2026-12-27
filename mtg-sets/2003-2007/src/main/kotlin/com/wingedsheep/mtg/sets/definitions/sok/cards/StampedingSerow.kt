package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val StampedingSerow = card("Stampeding Serow") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Antelope Beast"
    power = 5
    toughness = 4
    oracleText = "Trample\n" +
        "At the beginning of your upkeep, return a green creature you control to its owner's hand."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature.withColor(Color.GREEN),
                    player = Player.You
                )
            )
            val returned = chooseExactly(
                1,
                from = candidates,
                prompt = "Return a green creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "150"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47c63065-6051-4193-8457-713a8a800393.jpg?1783944132"
        ruling("2014-02-01", "You choose a creature and return it all during resolution of the triggered ability. This means that if you control two of these, there is no way to end up returning only one creature.")
        ruling("2014-02-01", "The ability that returns a creature doesn’t target anything. You can return a creature with shroud or protection from green, for example. You don’t decide which creature to return until the ability resolves. If you control no other green creatures, you must return Stampeding Serow itself.")
    }
}
