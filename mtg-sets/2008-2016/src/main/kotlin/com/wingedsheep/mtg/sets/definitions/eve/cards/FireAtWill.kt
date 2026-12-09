package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Fire at Will
 * {R/W}{R/W}{R/W}
 * Instant
 * Fire at Will deals 3 damage divided as you choose among one, two, or three target attacking or
 * blocking creatures.
 */
val FireAtWill = card("Fire at Will") {
    manaCost = "{R/W}{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Instant"
    oracleText = "Fire at Will deals 3 damage divided as you choose among one, two, or three target " +
        "attacking or blocking creatures."

    spell {
        target = TargetObject(filter = TargetFilter.AttackingOrBlockingCreature, count = 3, minCount = 1)
        effect = Effects.DividedDamage(total = 3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Pete Venters"
        flavorText = "\"Make these shots count. The more foes we drop now, the fewer we'll have trying " +
            "to kill us later.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53617fbc-a6e9-4f06-8c4b-4699325cdcac.jpg"
    }
}
