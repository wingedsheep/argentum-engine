package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DisruptorPistol = card("Disruptor Pistol") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}, Sacrifice this artifact: It deals 5 damage to target creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(5, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "177"
        artist = "Jason Smith"
        flavorText = "The trusty disruptor pistol not only dissolves matter, but it's heavy enough to serve as a cudgel."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b3ba275-0671-4328-a337-9de498ec2d99.jpg?1785981166"
    }
}
