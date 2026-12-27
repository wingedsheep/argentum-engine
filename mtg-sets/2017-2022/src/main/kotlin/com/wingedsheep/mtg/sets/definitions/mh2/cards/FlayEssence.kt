package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FlayEssence = card("Flay Essence") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile target creature or planeswalker. You gain life equal to the number of counters on it."

    spell {
        val x = target(Targets.CreatureOrPlaneswalker)
        effect = Effects.Pipeline {
            val counters = storeNumber(DynamicAmounts.countersOn(x, null))
            run(Effects.Exile(x))
            run(Effects.GainLife(counters.amount))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Bastien L. Deharme"
        flavorText = "\"Your argument as to why I should spare you lacked substance. Now, so do you.\"\n—Geyadrone Dihada"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/297eaa16-890b-41dc-a470-fa8c313e6e1b.jpg?1783926861"
        ruling("2021-06-18", "Flay Essence counts the number of counters of all kinds that the creature or planeswalker had on it when it was on the battlefield.")
    }
}
