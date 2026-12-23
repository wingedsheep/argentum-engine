package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.core.Step


/**
 * Sacred Mesa
 * {2}{W}
 * Enchantment
 * At the beginning of your upkeep, sacrifice this enchantment unless you sacrifice a Pegasus.
 * {1}{W}: Create a 1/1 white Pegasus creature token with flying.
 */
val SacredMesa = card("Sacred Mesa") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you sacrifice a Pegasus.\n{1}{W}: Create a 1/1 white Pegasus creature token with flying."
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(cost = Costs.pay.Sacrifice(GameObjectFilter.Permanent.withSubtype("Pegasus")), suffer = SacrificeSelfEffect)
    }
    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Pegasus"),
            keywords = setOf(Keyword.FLYING)
        )
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Margaret Organ-Kean"
        flavorText = "\"Do not go there, do not go / unless you rise on wings, unless you walk on hooves.\"\n—\"Song to the Sun,\" Femeref song"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/6622f325-6bc3-49dc-ba8e-154e70772dd5.jpg"
        ruling("2004-10-04", "It can be used during upkeep to create a Pegasus token in time for it to be sacrificed.")
    }
}
