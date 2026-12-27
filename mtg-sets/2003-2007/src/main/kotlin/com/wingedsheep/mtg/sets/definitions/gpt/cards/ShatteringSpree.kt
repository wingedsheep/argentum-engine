package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShatteringSpree = card("Shattering Spree") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Replicate {R} (When you cast this spell, copy it for each time you paid its replicate cost. You " +
        "may choose new targets for the copies.)\n" +
        "Destroy target artifact."

    keywordAbility(KeywordAbility.replicate("{R}"))

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "Pat Lee"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6dcff21-5900-43c4-a38b-cdc19c704ce4.jpg?1783943498"
        ruling("2024-01-12", "As the replicate triggered ability resolves, you'll copy Shattering Spree for each time you paid its replicate cost, even if the original spell is no longer on the stack at that time (perhaps because it was countered).")
        ruling("2024-01-12", "The copies that replicate creates are created on the stack, so they're not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
    }
}
