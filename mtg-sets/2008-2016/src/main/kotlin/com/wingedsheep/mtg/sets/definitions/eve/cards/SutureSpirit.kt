package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Suture Spirit
 * {1}{W}
 * Creature — Spirit
 * 1/1
 * Flying
 * {W/B}{W/B}{W/B}: Regenerate target creature.
 */
val SutureSpirit = card("Suture Spirit") {
    manaCost = "{1}{W}"
    colorIdentity = "WB"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{W/B}{W/B}{W/B}: Regenerate target creature."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{W/B}{W/B}{W/B}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.Regenerate(creature)
        description = "{W/B}{W/B}{W/B}: Regenerate target creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Larry MacDougall"
        flavorText = "Is her need to heal born out of compassion or penance?"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08520f97-e7f5-45fc-9423-fa6a3a507671.jpg"
    }
}
