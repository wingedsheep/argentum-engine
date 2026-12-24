package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val DocksideExtortionist = card("Dockside Extortionist") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Pirate"
    power = 1
    toughness = 2
    oracleText = "When this creature enters, create X Treasure tokens, where X is the number of artifacts and " +
        "enchantments your opponents control. (Treasure tokens are artifacts with \"{T}, Sacrifice this " +
        "token: Add one mana of any color.\")"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateTreasure(
            count = DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.ArtifactOrEnchantment).count(),
            imageUri = "https://cards.scryfall.io/normal/front/e/6/e6fa7d35-9a7a-40fc-9b97-b479fc157ab0.jpg?1783932824",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Forrest Imel"
        flavorText = "\"A small price to keep such pretty things safe!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/7/571bc9eb-8d13-4008-86b5-2e348a326d58.jpg?1783932806"
        ruling("2025-10-02", "If an opponent controls an artifact that's also an enchantment, that permanent is counted only once for Dockside Extortionist's ability.")
    }
}
