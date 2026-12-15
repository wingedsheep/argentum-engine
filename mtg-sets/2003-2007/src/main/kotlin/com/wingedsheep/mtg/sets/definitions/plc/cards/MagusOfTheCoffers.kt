package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Magus of the Coffers
 * {4}{B}
 * Creature — Human Wizard
 * 4/4
 * {2}, {T}: Add {B} for each Swamp you control.
 *
 * Cabal Coffers' mana ability on a creature; the {T} cost is subject to the engine's usual
 * summoning-sickness check for creatures.
 */
val MagusOfTheCoffers = card("Magus of the Coffers") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 4
    toughness = 4
    oracleText = "{2}, {T}: Add {B} for each Swamp you control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.AddMana(
            Color.BLACK,
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.SWAMP)).count()
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Don Hazeltine"
        flavorText = "All that remains of the Cabal are the echoes in its deepest vault. Yet those who hear " +
            "the echoes feel a power undiminished by the dust of ages."
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf6b93ea-8ada-404c-9920-7976690c3e8c.jpg?1783943154"
    }
}
