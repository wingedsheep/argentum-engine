package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Vertigo = card("Vertigo") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Vertigo deals 2 damage to target creature with flying. That creature loses flying until end of turn."

    spell {
        val t = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(2, t) then Effects.RemoveKeyword(Keyword.FLYING, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "222"
        artist = "Drew Tucker"
        flavorText = "\"I saw the wizard gesturing, but I didn't guess his plan until my Aesthir cried out and went into a dive.\"\n—Arna Kennerüd, Skyknight"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/3067e7af-7bbd-48c1-9f1d-df2a91a0ec54.jpg?1783947482"
    }
}
