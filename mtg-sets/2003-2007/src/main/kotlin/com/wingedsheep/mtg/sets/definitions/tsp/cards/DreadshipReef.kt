package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dreadship Reef
 * Land
 * {T}: Add {C}.
 * {1}, {T}: Put a storage counter on this land.
 * {1}, Remove X storage counters from this land: Add X mana in any combination of {U} and/or {B}.
 *
 * Time Spiral's storage-land cycle: unlike the Fallen Empires vaults, the cash-out ability costs
 * {1} instead of {T}, so it works while the land is tapped (and the {1} may come from the land's
 * own {C}). Its X, chosen by the counter-removal cost, is the amount split between the two colors.
 */
val DreadshipReef = card("Dreadship Reef") {
    typeLine = "Land"
    colorIdentity = "UB"
    oracleText = "{T}: Add {C}.\n" +
        "{1}, {T}: Put a storage counter on this land.\n" +
        "{1}, Remove X storage counters from this land: Add X mana in any combination of {U} and/or {B}."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.STORAGE, 1, EffectTarget.Self)
        description = "{1}, {T}: Put a storage counter on this land."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RemoveXCounters(counterType = CounterType.STORAGE, self = true),
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
        effect = Effects.AddManaInAnyCombination(
            amount = DynamicAmounts.xValue(),
            allowedColors = setOf(Color.BLUE, Color.BLACK),
        )
        description = "{1}, Remove X storage counters from this land: Add X mana in any combination of {U} and/or {B}."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "271"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4a83915-07b7-4912-bdf2-089b05796378.jpg?1783943194"
    }
}
