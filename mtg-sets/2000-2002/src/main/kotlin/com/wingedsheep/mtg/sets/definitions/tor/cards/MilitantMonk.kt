package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.dsl.Targets


/**
 * Militant Monk
 * {1}{W}{W}
 * Creature — Human Monk Cleric
 * 2/1
 * Vigilance
 * {T}: Prevent the next 1 damage that would be dealt to any target this turn.
 */
val MilitantMonk = card("Militant Monk") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Monk Cleric"
    oracleText = "Vigilance\n{T}: Prevent the next 1 damage that would be dealt to any target this turn."
    power = 2
    toughness = 1
    keywords(Keyword.VIGILANCE)
    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(1, t)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/886a3cfd-7f83-480a-bb22-eec67ad35e4f.jpg"
    }
}
