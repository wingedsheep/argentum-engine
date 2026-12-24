package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BalanceOfTerror = card("Balance of Terror") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Destroy up to one other target artifact or enchantment.\n" +
        "II, III — Exile up to one other target permanent you control. Return that card to the battlefield " +
        "under its owner's control at the beginning of the next end step."

    sagaChapter(1) {
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment).other(), optional = true)
        effect = Effects.Destroy(t)
    }

    sagaChapter(2) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl()).other(), optional = true)
        effect = Patterns.Exile.exileUntilEndStep(t)
    }

    sagaChapter(3) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl()).other(), optional = true)
        effect = Patterns.Exile.exileUntilEndStep(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Jason Raish"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fc3e03e-29bd-4d69-b1c1-438183f39eb5.jpg?1793281149"
        ruling("2026-10-07", "Auras attached to the exiled permanent will be put into their owners' graveyards. Equipment attached to the exiled permanent will become unattached and remain on the battlefield. Any counters on the exiled permanent will cease to exist. Once the exiled permanent returns, it's considered a new object with no relation to the object that it was.")
        ruling("2026-10-07", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
    }
}
