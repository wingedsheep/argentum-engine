package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rimebound Dead
 * {B}
 * Snow Creature — Skeleton
 * 1/1
 *
 * {S}: Regenerate this creature. ({S} can be paid with one mana from a snow source.)
 */
val RimeboundDead = card("Rimebound Dead") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Snow Creature — Skeleton"
    oracleText = "{S}: Regenerate this creature. ({S} can be paid with one mana from a snow source.)"
    power = 1
    toughness = 1

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Dave Kendall"
        flavorText = "\"Tresserhorn is ours now. Dredge the lake and bring me all the bones you find. We'll build you a new army, the likes of which Terisiare has never seen.\"\n—Heidar, Rimewind master, to Haakon"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6877469b-f14e-4121-aa5d-6cea92ab7278.jpg"
    }
}
