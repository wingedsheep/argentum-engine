package com.wingedsheep.mtg.sets.definitions.gs1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RhythmicWaterVortex = card("Rhythmic Water Vortex") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return up to two target creatures to their owner's hand.\n" +
        "Search your library and/or graveyard for a card named Mu Yanling, reveal it, and put it into your hand. If you search your library this way, shuffle."

    spell {
        val creatures = targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.ForEachTargetOf(creatures, Effects.ReturnToHand(EffectTarget.IterationEntity)) then
            Patterns.Library.searchLibraryAndOrGraveyard(
                filter = GameObjectFilter.Any.named("Mu Yanling"),
                reveal = true
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Xin-Yu Liu"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be82ea29-66d4-471d-bef7-c6524207b96d.jpg?1783934631"
    }
}
