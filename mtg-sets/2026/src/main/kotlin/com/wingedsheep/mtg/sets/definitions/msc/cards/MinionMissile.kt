package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MinionMissile = card("Minion Missile") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature or discard a card.\n" +
        "Destroy target creature. Minion Missile deals 2 damage to that creature's controller."

    additionalCost(Costs.additional.Choice(
        Costs.additional.SacrificePermanent(GameObjectFilter.Creature),
        Costs.additional.DiscardCards(1)
    ))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Destroy(t) then Effects.DealDamage(2, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "663"
        artist = "Aniekan Udofia"
        flavorText = "\"You're fired!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc8567c6-f409-44d4-a19c-480c6e4abe56.jpg?1783903059"
    }
}
