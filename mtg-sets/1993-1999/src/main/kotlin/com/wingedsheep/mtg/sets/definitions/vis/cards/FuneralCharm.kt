package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FuneralCharm = card("Funeral Charm") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Target player discards a card.\n" +
        "• Target creature gets +2/-1 until end of turn.\n" +
        "• Target creature gains swampwalk until end of turn. (It can't be blocked as long as defending " +
        "player controls a Swamp.)"

    spell {
        modal(chooseCount = 1) {
            mode("Target player discards a card") {
                val player = target(Targets.Player)
                effect = Effects.Discard(1, player)
            }
            mode("Target creature gets +2/-1 until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(2, -1, creature)
            }
            mode("Target creature gains swampwalk until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.SWAMPWALK, creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Greg Spalenka"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e79d7240-2014-4838-bace-80666192a73e.jpg?1783946994"
    }
}
