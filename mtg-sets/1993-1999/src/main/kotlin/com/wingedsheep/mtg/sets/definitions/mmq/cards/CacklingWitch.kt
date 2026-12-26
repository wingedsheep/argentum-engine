package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CacklingWitch = card("Cackling Witch") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{X}{B}, {T}, Discard a card: Target creature gets +X/+0 until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{B}"), Costs.Tap, Costs.DiscardCard)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Brian Despain"
        flavorText = "The touch of his madness can drive anyone into a killing frenzy."
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cec755ee-b4c0-47fd-9e61-9a3161766de6.jpg?1783945957"
    }
}
