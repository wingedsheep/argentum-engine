package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chilling Shade
 * {2}{B}
 * Snow Creature — Shade
 * 1/1
 *
 * Flying
 * {S}: This creature gets +1/+1 until end of turn. ({S} can be paid with one mana from a snow source.)
 */
val ChillingShade = card("Chilling Shade") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Snow Creature — Shade"
    oracleText = "Flying\n" +
        "{S}: This creature gets +1/+1 until end of turn. ({S} can be paid with one mana from a snow source.)"
    power = 1
    toughness = 1

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Jeff Nentrup"
        flavorText = "Rimewind necromancers caught travelers in mystical blizzards then trapped their spirits in the mist of their final frozen breaths."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d050c8b9-2b5a-4025-9886-73c418f4e22f.jpg"
    }
}
