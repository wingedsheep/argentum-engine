package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val RhysticCircle = card("Rhystic Circle") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{1}: Any player may pay {1}. If no one does, the next time a source of your choice would deal " +
        "damage to you this turn, prevent that damage."

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.UnlessAnyPlayerPays(
            Costs.pay.Mana("{1}"),
            Effects.Pipeline {
                val source = chooseDamageSource()
                run(Effects.PreventDamage(
                    sources = PreventionSourceFilter.Specific(source.asTarget),
                    nextInstanceOnly = true
                ))
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Alan Pollack"
        flavorText = "The circle buys time—an important commodity in battle."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a76711e-b508-4bb7-a87c-911a11905af3.jpg?1783945795"
        ruling("2004-10-04", "Can’t be used to prevent damage to your creatures, just to you.")
    }
}
