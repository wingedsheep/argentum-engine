package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WormfangTurtle = card("Wormfang Turtle") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Nightmare Turtle Beast"
    power = 2
    toughness = 4
    oracleText = "When this creature enters, exile a land you control.\n" +
        "When this creature leaves the battlefield, return the exiled card to the battlefield under its owner's control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val land = chooseExactly(
                1, gather(GameObjectFilter.Land.youControl()),
                prompt = "Choose a land you control to exile",
                selectedLabel = "Exile",
                useTargetingUI = true,
            )
            exile(land, linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48404362-7579-4896-a71a-8eb40e5ac416.jpg"
    }
}
