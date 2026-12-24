package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard

val TheEighthDoctor = card("The Eighth Doctor") {
    manaCost = "{4}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 4
    toughness = 4
    oracleText = "When The Eighth Doctor enters, mill three cards.\n" +
        "Once during each of your turns, you may play a historic land or cast a historic permanent spell " +
        "from your graveyard. If you do, it gains \"If this permanent would leave the battlefield, exile it " +
        "instead of putting it anywhere else.\""

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.mill(3)
    }

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Permanent and GameObjectFilter.Historic,
            duringYourTurnOnly = true,
            oncePerTurn = true,
            playsLands = true,
            exileOnLeave = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Aurore Folny"
        flavorText = "\"Physician, heal thyself.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a26bf6fd-ced3-4c37-8adb-9a75c6d6d5cc.jpg?1783914635"
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
    }
}
