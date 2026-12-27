package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OverwhelmingIntellect = card("Overwhelming Intellect") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target creature spell. Draw cards equal to that spell's mana value."

    spell {
        val t = target(TargetFilter.CreatureSpellOnStack)
        effect = Effects.Pipeline {
            val mana = storeNumber(DynamicAmounts.manaValueOf(t))
            run(Effects.CounterSpell())
            run(Effects.DrawCards(mana.amount))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"My brain hurts.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbeea686-7efc-48f5-b90b-bf1befc76a30.jpg?1783944160"
    }
}
