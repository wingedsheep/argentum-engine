package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MemnarchTheWarden = card("Memnarch, the Warden") {
    manaCost = "{10}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Wizard"
    power = 8
    toughness = 9
    oracleText = "Indestructible\n" +
        "When Memnarch enters, create two 1/1 colorless Myr artifact creature tokens.\n" +
        "Whenever Memnarch attacks, draw a card for each artifact you control."

    keywords(Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Myr"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/e/4/e41f83c6-c20f-455a-b630-5fad99fa54ad.jpg?1789737643"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Gaboleps"
        flavorText = "In the gleam between metal and suns, Memnarch found meaning."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60d05210-c2b1-4248-a470-e0f8123d33f8.jpg?1789644424"
    }
}
