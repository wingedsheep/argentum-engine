package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GreelMindRaker = card("Greel, Mind Raker") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Horror Spellshaper"
    power = 3
    toughness = 3
    oracleText = "{X}{B}, {T}, Discard two cards: Target player discards X cards at random."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{B}"), Costs.Tap, Costs.Discard(count = 2))
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            val discarded = chooseRandom(DynamicAmounts.xValue(), hand)
            discard(discarded, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Brom"
        flavorText = "\"You're Latulla's gift to me, and I always play with my presents.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9d1f317-efd1-4595-92e2-44815a2b8147.jpg?1783945784"
    }
}
