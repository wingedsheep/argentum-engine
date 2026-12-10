package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Scarblade Elite — Morningtide #77
 * {B}{B} · Creature — Elf Assassin · 2/2
 *
 * {T}, Exile an Assassin card from your graveyard: Destroy target creature.
 */
val ScarbladeElite = card("Scarblade Elite") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elf Assassin"
    power = 2
    toughness = 2
    oracleText = "{T}, Exile an Assassin card from your graveyard: Destroy target creature."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.ExileFromGraveyard(1, GameObjectFilter.Any.withSubtype(Subtype.ASSASSIN)),
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Greg Staples"
        flavorText = "\"Rejoice, eyeblight. In your last hours above the earth, those who bury you will " +
            "finally make you beautiful.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1bd5c2b6-fcb2-4865-a0e5-9af59d94ae5a.jpg?1783942791"
    }
}
