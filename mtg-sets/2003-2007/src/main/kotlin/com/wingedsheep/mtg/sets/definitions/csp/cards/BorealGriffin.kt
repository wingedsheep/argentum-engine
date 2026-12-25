package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Boreal Griffin
 * {3}{W}{W}
 * Snow Creature — Griffin
 * 3/2
 *
 * Flying
 * {S}: This creature gains first strike until end of turn. ({S} can be paid with one mana from a snow source.)
 */
val BorealGriffin = card("Boreal Griffin") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Snow Creature — Griffin"
    oracleText = "Flying\n" +
        "{S}: This creature gains first strike until end of turn. ({S} can be paid with one mana from a snow source.)"
    power = 3
    toughness = 2

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Cyril Van Der Haegen"
        flavorText = "\"More than snow falls from the Boreal skies.\"\n—Arkin Egilsson, skycaptain"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36638e20-0a1d-4ea3-936c-2ea74add868a.jpg"
    }
}
