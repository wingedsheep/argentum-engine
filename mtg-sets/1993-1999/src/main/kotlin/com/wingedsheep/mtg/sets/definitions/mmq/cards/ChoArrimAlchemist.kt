package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val ChoArrimAlchemist = card("Cho-Arrim Alchemist") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{1}{W}{W}, {T}, Discard a card: The next time a source of your choice would deal damage to you " +
        "this turn, prevent that damage. You gain life equal to the damage prevented this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}{W}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(),
            onPrevented = Effects.GainLife(DynamicAmounts.preventedDamage())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42c9d49d-61eb-4f33-b06b-03bdd990efd0.jpg?1783945984"
    }
}
