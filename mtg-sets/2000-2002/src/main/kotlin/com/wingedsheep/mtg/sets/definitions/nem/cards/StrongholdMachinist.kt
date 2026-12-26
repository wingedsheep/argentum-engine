package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Stronghold Machinist
 * {2}{U}
 * Creature — Human Spellshaper
 * 1/1
 * {U}{U}, {T}, Discard a card: Counter target noncreature spell.
 */
val StrongholdMachinist = card("Stronghold Machinist") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Spellshaper"
    oracleText = "{U}{U}, {T}, Discard a card: Counter target noncreature spell."
    power = 1
    toughness = 1
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}{U}"), Costs.Tap, Costs.DiscardCard)
        val t = target(TargetFilter.NoncreatureSpellOnStack)
        effect = Effects.CounterSpell()
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Terese Nielsen"
        flavorText = "She stretches the laws of physics until they snap."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3567b4e-6e31-40b0-83ea-4a2a58bd637c.jpg"
    }
}
