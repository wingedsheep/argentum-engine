package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val Schismotivate = card("Schismotivate") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Target creature gets +4/+0 until end of turn. Another target creature gets -4/-0 until end of turn."

    spell {
        val boosted = target(TargetFilter.Creature)
        val weakened = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.ModifyStats(4, 0, boosted) then Effects.ModifyStats(-4, 0, weakened)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Ron Spencer"
        flavorText = "\"I ran the experiment through the brain of a schizophrenic lab-goblin. My burners' flames fell asleep while the beakers jumped about and shattered. Success!\"\n—Myznar, Izzet psychomancer"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98510af3-a884-417a-8cd9-991890d42919.jpg"
    }
}
