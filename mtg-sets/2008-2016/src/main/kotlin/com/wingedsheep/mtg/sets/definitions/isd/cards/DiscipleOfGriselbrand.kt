package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Disciple of Griselbrand
 * {1}{B}
 * Creature — Human Cleric
 * 1/1
 * {1}, Sacrifice a creature: You gain life equal to the sacrificed creature's toughness.
 *
 * The toughness is the sacrificed creature's last-known value, read through
 * [DynamicAmounts.sacrificedToughness] as Kheru Dreadmaw does. It may sacrifice itself.
 */
val DiscipleOfGriselbrand = card("Disciple of Griselbrand") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{1}, Sacrifice a creature: You gain life equal to the sacrificed creature's toughness."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.Sacrifice(GameObjectFilter.Creature),
        )
        effect = Effects.GainLife(DynamicAmounts.sacrificedToughness())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Clint Cearley"
        flavorText = "The demon Griselbrand dared to stand against Avacyn, earning him the loathing of thousands and the admiration of a few."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c4acaa1-7d99-41ce-81ce-f6aef3e4dc1d.jpg?1783940957"
        ruling(
            "2011-09-22",
            "The amount of life you gain is equal to the toughness of the creature as it last existed on the battlefield, not its toughness in the graveyard.",
        )
    }
}
