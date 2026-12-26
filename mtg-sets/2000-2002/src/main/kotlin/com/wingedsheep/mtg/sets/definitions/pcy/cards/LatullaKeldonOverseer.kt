package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LatullaKeldonOverseer = card("Latulla, Keldon Overseer") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Spellshaper"
    power = 3
    toughness = 3
    oracleText = "{X}{R}, {T}, Discard two cards: Latulla deals X damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{R}"), Costs.Tap, Costs.Discard(count = 2))
        val t = target(Targets.Any)
        effect = Effects.DealXDamage(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Brom"
        flavorText = "\"Everything around her suffers.\"\n—Haddad, Kipamu soldier"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd3c7b0c-98bd-4c63-bbb0-80484a5ab26f.jpg?1783945777"
    }
}
