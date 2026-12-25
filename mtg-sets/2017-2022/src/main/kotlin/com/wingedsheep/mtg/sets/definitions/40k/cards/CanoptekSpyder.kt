package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CanoptekSpyder = card("Canoptek Spyder") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Spider"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Fabricator Claw Array — Whenever another nontoken artifact creature or Vehicle you control " +
        "enters, draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.another(
            GameObjectFilter.ArtifactCreature.nontoken().youControl() or
                GameObjectFilter.Any.withSubtype("Vehicle").nontoken().youControl()
        ).enters()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Wisnu Tan"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56ae1e4b-b620-480b-b6fc-66f2137d7d89.jpg?1783920826"
    }
}
