package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WormfangNewt = card("Wormfang Newt") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Nightmare Salamander Beast"
    power = 2
    toughness = 2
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
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Doug Chaffee"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df8012c1-76ec-4c36-8b38-5bc41ce5e156.jpg"
    }
}
