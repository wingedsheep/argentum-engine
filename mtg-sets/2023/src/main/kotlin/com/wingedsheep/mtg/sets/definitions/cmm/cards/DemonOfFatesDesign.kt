package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DemonOfFatesDesign = card("Demon of Fate's Design") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment Creature — Demon"
    power = 6
    toughness = 6
    oracleText = "Flying, trample\n" +
        "Once during each of your turns, you may cast an enchantment spell by paying life equal to its " +
        "mana value rather than paying its mana cost.\n" +
        "{2}{B}, Sacrifice another enchantment: This creature gets +X/+0 until end of turn, where X is the " +
        "sacrificed enchantment's mana value."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    staticAbility {
        ability = GrantAlternativeCastingCost(
            cost = "{0}",
            additionalCosts = listOf(Costs.additional.PayLifeEqualToManaValueOfSpell),
            spellFilter = GameObjectFilter.Enchantment,
            oncePerTurn = true,
            duringYourTurnOnly = true
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.SacrificeAnother(GameObjectFilter.Enchantment))
        effect = Effects.ModifyStats(DynamicAmounts.sacrificedManaValue(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "731"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/265aac73-bcbb-4332-940b-96e1e312bbf8.jpg?1783915482"
        ruling("2023-07-28", "If you cast a spell with {X} in its mana cost this way, the only legal choice for X is 0.")
        ruling("2023-07-28", "If you cast a spell for another cost \"rather than paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, those must be paid to cast the card.")
    }
}
