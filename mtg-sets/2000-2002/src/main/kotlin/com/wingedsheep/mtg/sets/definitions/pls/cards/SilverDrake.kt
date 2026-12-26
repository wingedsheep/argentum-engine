package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SilverDrake = card("Silver Drake") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, return a white or blue creature you control to its owner's hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(
                filter = GameObjectFilter.Creature.withAnyColor(Color.WHITE, Color.BLUE),
                player = Player.You
            )
            val returned = chooseExactly(
                1, from = candidates,
                prompt = "Return a white or blue creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac35ee86-96b2-47aa-a1ba-2988737f11ee.jpg?1783945602"
        ruling("2004-10-04", "You choose the creature to return on resolution of the triggered ability. This is not targeted.")
    }
}
