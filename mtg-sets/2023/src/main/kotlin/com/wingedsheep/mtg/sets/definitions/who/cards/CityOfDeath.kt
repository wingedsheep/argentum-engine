package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CityOfDeath = card("City of Death") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after VI.)\n" +
        "I — Create a Treasure token.\n" +
        "II, III, IV, V, VI — Create a token that's a copy of target non-Saga token you control."

    sagaChapter(1) {
        effect = Effects.CreateTreasure()
    }

    sagaChapter(2) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().token().notSubtype(Subtype("Saga"))))
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    sagaChapter(3) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().token().notSubtype(Subtype("Saga"))))
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    sagaChapter(4) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().token().notSubtype(Subtype("Saga"))))
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    sagaChapter(5) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().token().notSubtype(Subtype("Saga"))))
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    sagaChapter(6) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().token().notSubtype(Subtype("Saga"))))
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Miklós Ligeti"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd4d9b25-02ea-4ce3-a35f-7f427a74f591.jpg?1783914644"
        ruling("2023-10-13", "If the copied token is copying something else (for example, if the copied token is one previously created by this ability), then the token enters the battlefield as whatever that token copied.")
        ruling("2023-10-13", "The token you create copies the original characteristics of the token as stated by the effect that created that token, (unless that token is copying something else; see below). It doesn't copy whether that token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2023-10-13", "If the copied token has {X} in its mana cost, X is considered to be 0.")
        ruling("2023-10-13", "Any enters-the-battlefield abilities of the copied token will trigger when the token enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the chosen token will also work.")
    }
}
