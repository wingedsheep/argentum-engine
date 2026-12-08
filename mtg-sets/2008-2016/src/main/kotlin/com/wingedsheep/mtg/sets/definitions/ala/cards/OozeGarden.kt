package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Ooze Garden
 * {1}{G}
 * Enchantment
 *
 * {1}{G}, Sacrifice a non-Ooze creature: Create an X/X green Ooze creature token, where X is the
 * sacrificed creature's power. Activate only as a sorcery.
 *
 * X reads the sacrifice-time snapshot of the sacrificed creature's power (`sacrificedPower()`),
 * i.e. its power as it last existed on the battlefield.
 */
val OozeGarden = card("Ooze Garden") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{1}{G}, Sacrifice a non-Ooze creature: Create an X/X green Ooze creature token, where X is the sacrificed creature's power. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{G}"),
            Costs.Sacrifice(GameObjectFilter.Creature.notSubtype(Subtype.OOZE)),
        )
        effect = Effects.CreateToken(
            power = 0,
            toughness = 0,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Ooze"),
            dynamicPower = DynamicAmounts.sacrificedPower(),
            dynamicToughness = DynamicAmounts.sacrificedPower(),
            imageUri = "https://cards.scryfall.io/normal/front/3/9/39a4b6d1-c5f5-4a2d-a00c-97f6395c941b.jpg?1783942525",
        )
        timing = TimingRule.SorcerySpeed
        description = "{1}{G}, Sacrifice a non-Ooze creature: Create an X/X green Ooze creature token, " +
            "where X is the sacrificed creature's power. Activate only as a sorcery."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Anthony S. Waters"
        flavorText = "Jund has little necromancy. Instead, the flesh of its dead gives rise to algal fiends."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/623e57ed-7ed7-4283-b48f-77ecacad70b0.jpg?1783942550"
        ruling("2008-10-01", "X is equal to the power of the sacrificed creature as it last existed on the battlefield.")
    }
}
