package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SawtoothLoon = card("Sawtooth Loon") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, return a white or blue creature you control to its owner's hand.\n" +
        "When this creature enters, draw two cards, then put two cards from your hand on the bottom of " +
        "your library."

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

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            run(Effects.DrawCards(2))
            val hand = gather(Zone.HAND)
            val returned = chooseExactly(2, from = hand, prompt = "Put two cards on the bottom of your library")
            toLibraryBottom(returned)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31b0a87f-e946-4ef1-b30d-fe32c19a0f52.jpg?1783945602"
        ruling("2022-12-08", "You choose which white or blue creature you control to return to its owner’s hand as the first triggered ability resolves. That creature isn’t targeted by the ability. You may choose Sawtooth Loon itself. If Sawtooth Loon is the only white or blue creature you control at that time, you must return it to its owner’s hand.")
    }
}
