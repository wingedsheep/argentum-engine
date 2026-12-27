package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SplitTailMiko = card("Split-Tail Miko") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fox Cleric"
    power = 1
    toughness = 1
    oracleText = "{W}, {T}: Prevent the next 2 damage that would be dealt to any target this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Kev Walker"
        flavorText = "\"I wish there were no use for those with my talents. I wish that I could walk Kamigawa forgotten and unneeded, with no war wounds to heal and no broken bones to mend.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/5/0528fe29-f3c1-4d10-9030-053c3de57b7b.jpg?1783944211"
    }
}
