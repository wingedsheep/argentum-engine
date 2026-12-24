package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StormShakerOfSkies = card("Storm, Shaker of Skies") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "When Storm enters, destroy up to one target artifact, enchantment, or creature with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment or GameObjectFilter.Creature.withKeyword(Keyword.FLYING)), optional = true)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "733"
        artist = "Craig Elliott"
        flavorText = "\"While storms are pliable things . . . at heart, they are indomitable.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9eadf356-105e-4a17-ab06-075ca662e963.jpg?1783903037"
    }
}
