package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Goblin Rimerunner
 * {2}{R}
 * Snow Creature — Goblin Warrior
 * 2/2
 *
 * {T}: Target creature can't block this turn.
 * {S}: This creature gains haste until end of turn. ({S} can be paid with one mana from a snow source.)
 */
val GoblinRimerunner = card("Goblin Rimerunner") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Snow Creature — Goblin Warrior"
    oracleText = "{T}: Target creature can't block this turn.\n" +
        "{S}: This creature gains haste until end of turn. ({S} can be paid with one mana from a snow source.)"
    power = 2
    toughness = 2

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.Tap
        effect = Effects.CantBlock(creature)
    }

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.GrantKeyword(Keyword.HASTE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Christopher Rush"
        flavorText = "Rimerunners set off avalanches to immobilize foes as well as to create more challenging slopes."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0254a437-5240-40ca-bf7b-d30b95942bf5.jpg"
    }
}
