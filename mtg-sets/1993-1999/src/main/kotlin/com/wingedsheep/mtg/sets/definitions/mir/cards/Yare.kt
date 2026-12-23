package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Yare = card("Yare") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature defending player controls gets +3/+0 until end of turn. That creature can block " +
        "up to two additional creatures this turn."

    spell {
        val creature = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.ModifyStats(3, 0, creature) then Effects.GrantStaticAbility(
            CanBlockAdditionalForCreatureGroup(count = 2, filter = GroupFilter.source()),
            creature,
            Duration.EndOfTurn,
            gainsAbility = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a14343d-c2cd-4a67-ae54-6b6a4677ca85.jpg?1783947114"
    }
}
