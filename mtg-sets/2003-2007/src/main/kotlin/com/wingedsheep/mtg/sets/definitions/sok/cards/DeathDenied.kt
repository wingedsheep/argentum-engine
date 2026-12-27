package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathDenied = card("Death Denied") {
    manaCost = "{X}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Arcane"
    oracleText = "Return X target creature cards from your graveyard to your hand."

    spell {
        val cards = targets(TargetFilter.CreatureInYourGraveyard, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(cards, Effects.Move(EffectTarget.IterationEntity, Zone.HAND))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Greg Hildebrandt"
        flavorText = "Takenuma was filled with a chorus of moans, shrieks, and wails. Some came from the living, some from the dying, and some, most horribly, from the dead."
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f66ddc5-f5e6-44de-8189-87b6521d1fea.jpg?1783944158"
    }
}
