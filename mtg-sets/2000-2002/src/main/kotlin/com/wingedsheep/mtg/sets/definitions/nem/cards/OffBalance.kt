package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OffBalance = card("Off Balance") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature can't attack or block this turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.CantAttack(t) then Effects.CantBlock(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Jeff Miracola"
        flavorText = "A heavy weapon deals plenty of damage—but it does have to hit."
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adafe5c4-8de0-4d38-919f-de96bc70c21b.jpg?1783945845"
        ruling("2004-10-04", "The ability only does something if used before attackers or blockers (as appropriate) are declared during a turn. If used after the creature is declared as an attacker or blocker, nothing happens.")
    }
}
