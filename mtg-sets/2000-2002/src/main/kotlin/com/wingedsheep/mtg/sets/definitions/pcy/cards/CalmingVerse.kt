package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CalmingVerse = card("Calming Verse") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy all enchantments you don't control. Then if you control an untapped land, destroy all " +
        "enchantments you control."

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Enchantment.youDontControl()) then
            Effects.If(
                Conditions.YouControl(GameObjectFilter.Land.untapped()),
                then = Effects.DestroyAll(GameObjectFilter.Enchantment.youControl())
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Rebecca Guay"
        flavorText = "The chattering forest fell silent as the otherworldly song began."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec38c856-dc21-450d-9aa6-da16c91a489a.jpg?1783945774"
        ruling("2004-10-04", "It checks if you control an untapped land during resolution.")
    }
}
