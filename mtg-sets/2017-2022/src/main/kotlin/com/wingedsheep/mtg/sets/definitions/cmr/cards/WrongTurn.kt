package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WrongTurn = card("Wrong Turn") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target opponent gains control of target creature. (If an attacking or blocking creature changes " +
        "controllers, it's removed from combat.)"

    spell {
        val opponent = target(Targets.Opponent)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GiveControl(creature, opponent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Filip Burburan"
        flavorText = "Its bewildered bellow was met with a stern \"shh.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b69687d-191a-4bca-b1f7-eea27847c1af.jpg?1783928845"
        ruling("2020-11-10", "A player gaining control of a creature doesn't cause that player to gain control of any Auras or Equipment attached to that creature.")
    }
}
