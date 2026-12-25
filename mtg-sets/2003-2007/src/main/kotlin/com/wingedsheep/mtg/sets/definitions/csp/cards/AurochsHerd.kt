package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AurochsHerd = card("Aurochs Herd") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Aurochs"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "When this creature enters, you may search your library for an Aurochs card, reveal it, put it into your hand, then shuffle.\n" +
        "Whenever this creature attacks, it gets +1/+0 until end of turn for each other attacking Aurochs."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Any.withSubtype("Aurochs"),
                destination = SearchDestination.HAND,
                reveal = true,
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val others = DynamicAmounts.battlefield(
            Player.Each, GameObjectFilter.Permanent.withSubtype("Aurochs").attacking(), excludeSelf = true
        ).count()
        effect = Effects.ModifyStats(others, DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d757b3ad-b808-4506-934e-727e065f66c1.jpg?1783943332"
    }
}
