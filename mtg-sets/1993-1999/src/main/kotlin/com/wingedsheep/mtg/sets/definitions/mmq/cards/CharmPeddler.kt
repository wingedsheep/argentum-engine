package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CharmPeddler = card("Charm Peddler") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{W}, {T}, Discard a card: The next time a source of your choice would deal damage to target " +
        "creature this turn, prevent that damage."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap, Costs.DiscardCard)
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventDamage(t, sources = PreventionSourceFilter.Chosen(), nextInstanceOnly = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/082e6ee3-cc1f-46c7-9d82-56751478b3cf.jpg?1783945984"
    }
}
