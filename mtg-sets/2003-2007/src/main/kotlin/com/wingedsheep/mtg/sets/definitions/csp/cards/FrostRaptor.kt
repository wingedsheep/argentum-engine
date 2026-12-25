package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Frost Raptor
 * {2}{U}
 * Snow Creature — Bird
 * 2/2
 *
 * Flying
 * {S}{S}: This creature gains shroud until end of turn. ({S} can be paid with one mana from a snow source. A creature with shroud can't be the target of spells or abilities.)
 */
val FrostRaptor = card("Frost Raptor") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Snow Creature — Bird"
    oracleText = "Flying\n" +
        "{S}{S}: This creature gains shroud until end of turn. ({S} can be paid with one mana from a snow source. A creature with shroud can't be the target of spells or abilities.)"
    power = 2
    toughness = 2

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{S}{S}")
        effect = Effects.GrantKeyword(Keyword.SHROUD, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34"
        artist = "Lars Grant-West"
        flavorText = "The Rimewind wizards strove to perpetuate a magical winter. Their unnatural snows birthed unnatural beasts."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4ab2f81a-fcbe-44d1-8281-04dd78bb9ea3.jpg"
    }
}
