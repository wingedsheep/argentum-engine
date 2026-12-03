package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Leeching Bite
 * {1}{G}
 * Instant
 * Target creature gets +1/+1 until end of turn. Another target creature gets -1/-1 until end of turn.
 *
 * Same shape as Drooling Groodion: two target requirements, the second wrapped in [TargetOther] so
 * it must be a different creature than the first.
 */
val LeechingBite = card("Leeching Bite") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+1 until end of turn. Another target creature gets -1/-1 " +
        "until end of turn."

    spell {
        val pumped = target(TargetFilter.Creature)
        val weakened = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.ModifyStats(1, 1, pumped) then Effects.ModifyStats(-1, -1, weakened)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Cos Koniotis"
        flavorText = "A substantial portion of Vorinclex's forces became fuel for the rest."
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c3bdbeb-c376-42bd-af2a-251cd7ac704c.jpg?1783941301"
    }
}
