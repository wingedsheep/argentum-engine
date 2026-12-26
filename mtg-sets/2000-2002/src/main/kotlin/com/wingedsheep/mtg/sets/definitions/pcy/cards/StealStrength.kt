package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val StealStrength = card("Steal Strength") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+1 until end of turn. Another target creature gets -1/-1 until end of turn."

    spell {
        val growing = target(TargetFilter.Creature)
        val shrinking = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.ModifyStats(1, 1, growing) then Effects.ModifyStats(-1, -1, shrinking)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "D. Alexander Gregory"
        flavorText = "With each grunt of pain from Haddad, Greel's grin widened."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/5470b3bb-5061-4beb-9f44-b56c3b2fd816.jpg?1783945781"
    }
}
