package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Abolish = card("Abolish") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You may discard a Plains card rather than pay this spell's mana cost.\n" +
        "Destroy target artifact or enchantment."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.DiscardCards(filter = Filters.PlainsCard)
        )
    )

    spell {
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Kev Walker"
        flavorText = "As war raged on, the young mages became more direct in their tactics, often at great cost."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c81ae90-5abd-4c79-b14a-d5f3a1daff38.jpg?1783945800"
    }
}
