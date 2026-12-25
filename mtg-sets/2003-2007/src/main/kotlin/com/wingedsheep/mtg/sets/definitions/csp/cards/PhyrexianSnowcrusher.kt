package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phyrexian Snowcrusher
 * {6}
 * Snow Artifact Creature — Phyrexian Juggernaut
 * 6/5
 *
 * This creature attacks each combat if able.
 * {1}{S}: This creature gets +1/+0 until end of turn. ({S} can be paid with one mana from a snow source.)
 */
val PhyrexianSnowcrusher = card("Phyrexian Snowcrusher") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Snow Artifact Creature — Phyrexian Juggernaut"
    oracleText = "This creature attacks each combat if able.\n" +
        "{1}{S}: This creature gets +1/+0 until end of turn. ({S} can be paid with one mana from a snow source.)"
    power = 6
    toughness = 5

    staticAbility {
        ability = MustAttack()
    }

    activatedAbility {
        cost = Costs.Mana("{1}{S}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Dave Allsop"
        flavorText = "Its plow wasn't designed for snow, but to carve a path through shrieking armies."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f3cf3d3-101e-4649-9495-8a95507d0283.jpg"
    }
}
