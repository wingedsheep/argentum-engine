package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val DownhillCharge = card("Downhill Charge") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "You may sacrifice a Mountain rather than pay this spell's mana cost.\n" +
        "Target creature gets +X/+0 until end of turn, where X is the number of Mountains you control."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.SacrificePermanent(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN))
        )
    )

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(
            power = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN)).count(),
            toughness = DynamicAmounts.fixed(0),
            target = t
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ebfc91c-d764-4e63-a428-82704f8bf1fd.jpg?1783945821"
    }
}
