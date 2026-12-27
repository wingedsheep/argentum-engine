package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Frostwalla = card("Frostwalla") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Lizard"
    power = 2
    toughness = 2
    oracleText = "{S}: This creature gets +2/+2 until end of turn. Activate only once each turn. ({S} can be paid with one mana from a snow source.)"

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "165"
        artist = "Lars Grant-West"
        flavorText = "Glare from the snows in the boreal expanse hides its true size."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fad4fc18-6f2c-45e4-a2c7-c2068b4f1a92.jpg?1783933099"
    }
}
