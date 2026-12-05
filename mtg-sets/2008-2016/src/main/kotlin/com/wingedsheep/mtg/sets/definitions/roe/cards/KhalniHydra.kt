package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Khalni Hydra
 * {G}{G}{G}{G}{G}{G}{G}{G}
 * Creature — Hydra
 * 8/8
 *
 * This spell costs {G} less to cast for each green creature you control.
 * Trample
 *
 * Self cost reduction: [CostModification.ReduceColoredPerUnit] removes one {G} per green creature
 * you control (counted on projected state as the spell is cast). Excess overflows onto generic, which
 * matches the ruling that an added generic tax (Lodestone Golem) is reduced too once the {G}s are gone.
 */
val KhalniHydra = card("Khalni Hydra") {
    manaCost = "{G}{G}{G}{G}{G}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hydra"
    oracleText = "This spell costs {G} less to cast for each green creature you control.\nTrample"
    power = 8
    toughness = 8

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceColoredPerUnit(
                symbols = "{G}",
                countSource = CostReductionSource.PermanentsYouControlMatching(
                    GameObjectFilter.Creature.withColor(Color.GREEN)
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "192"
        artist = "Todd Lockwood"
        flavorText = "\"In ages past, bargains were struck and promises were made. Now we must collect on our " +
            "debt. Begin the hymns.\"\n—Moruul, Khalni druid"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d27a00e-4402-4410-bab7-ccb34a0de72f.jpg?1783941964"
        ruling(
            "2010-06-15",
            "For the purpose of determining the cost reduction, the number of green creatures you control is " +
                "checked as you cast Khalni Hydra, before your last chance to activate mana abilities to pay for " +
                "it. For example, if you control Wild Cantor (a red and green creature with the ability " +
                "\"Sacrifice Wild Cantor: Add one mana of any color.\") as you cast Khalni Hydra, first the cost " +
                "to cast Khalni Hydra is reduced by {G}, then you could sacrifice Wild Cantor for mana to help " +
                "pay for it."
        )
        ruling("2010-06-15", "Khalni Hydra's cost reduction effect doesn't change its mana cost or mana value.")
        ruling(
            "2010-06-15",
            "If an effect (such as the one from Lodestone Golem) imposes an additional generic mana cost to " +
                "casting Khalni Hydra, the Hydra's ability will reduce it too. It'll reduce the amount of green " +
                "mana you need to spend first, though."
        )
    }
}
