package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MindGames = card("Mind Games") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Buyback {2}{U} (You may pay an additional {2}{U} as you cast this spell. If you do, put this card " +
        "into your hand as it resolves.)\n" +
        "Tap target artifact, creature, or land."

    keywordAbility(KeywordAbility.buyback("{2}{U}"))

    spell {
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4da50979-1f5d-48d1-9406-dfc785273c04.jpg?1783946567"
    }
}
