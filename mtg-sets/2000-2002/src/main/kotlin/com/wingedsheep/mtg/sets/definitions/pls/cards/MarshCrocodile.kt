package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MarshCrocodile = card("Marsh Crocodile") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Crocodile"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, return a blue or black creature you control to its owner's hand.\n" +
        "When this creature enters, each player discards a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(
                filter = GameObjectFilter.Creature.withAnyColor(Color.BLUE, Color.BLACK),
                player = Player.You
            )
            val returned = chooseExactly(
                1, from = candidates,
                prompt = "Return a blue or black creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.EachPlayerDiscards()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "115"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/813279d1-d7bd-4d49-bd9d-fc9a6595dd39.jpg?1783945605"
        ruling("2004-10-04", "Both triggered abilities trigger at the same time so you can decide which order they go on the stack.")
        ruling("2004-10-04", "This card can return itself to your hand.")
        ruling("2004-10-04", "You choose the creature to return on resolution of the triggered ability. This is not targeted.")
    }
}
