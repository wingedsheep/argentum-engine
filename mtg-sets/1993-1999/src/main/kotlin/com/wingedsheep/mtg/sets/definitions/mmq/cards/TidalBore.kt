package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TidalBore = card("Tidal Bore") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may return an Island you control to its owner's hand rather than pay this spell's mana cost.\n" +
        "You may tap or untap target creature."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ReturnToHand(GameObjectFilter.Land.withSubtype(Subtype.ISLAND), count = 1)
        )
    )

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.May(Effects.Modal(modes = listOf(Mode.noTarget(Effects.Tap(t)), Mode.noTarget(Effects.Untap(t))), countsAsModalSpell = false))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Frank Kelly Freas"
        flavorText = "The dry riverbed became a raging torrent, and the Cho-Arrim claimed their prize."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f68fd547-59fb-41e6-be55-1ec17fe2840b.jpg?1783945958"
    }
}
