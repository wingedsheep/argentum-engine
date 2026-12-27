package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Krosan Constrictor
 * {3}{G}
 * Creature — Snake
 * 2/2
 * Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)
 * {T}: Target black creature gets -2/-0 until end of turn.
 */
val KrosanConstrictor = card("Krosan Constrictor") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    oracleText = "Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)\n{T}: Target black creature gets -2/-0 until end of turn."
    power = 2
    toughness = 2
    keywords(Keyword.SWAMPWALK)
    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.withColor(Color.BLACK))
        effect = Effects.ModifyStats(-2, 0, t)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Jim Nelson"
        flavorText = "\"It's a slithering, coldblooded menace. I've gotta respect that.\"\n—Braids, dementia summoner"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f24b3479-18c3-4c43-b8d1-8b4a25d271a7.jpg"
    }
}
