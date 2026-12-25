package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thermopod
 * {4}{R}
 * Snow Creature — Slug
 * 4/3
 *
 * {S}: This creature gains haste until end of turn. ({S} can be paid with one mana from a snow source.)
 * Sacrifice a creature: Add {R}.
 */
val Thermopod = card("Thermopod") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Snow Creature — Slug"
    oracleText = "{S}: This creature gains haste until end of turn. ({S} can be paid with one mana from a snow source.)\n" +
        "Sacrifice a creature: Add {R}."
    power = 4
    toughness = 3

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.GrantKeyword(Keyword.HASTE, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature)
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Dan Dos Santos"
        flavorText = "Slicking the ice with its heated underside, the thermopod skates at great speed to overtake its prey."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c09475e9-d6c1-4d4b-905e-40bc30405725.jpg"
    }
}
