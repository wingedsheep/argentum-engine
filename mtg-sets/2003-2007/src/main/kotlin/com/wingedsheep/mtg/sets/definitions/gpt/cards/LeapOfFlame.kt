package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LeapOfFlame = card("Leap of Flame") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Replicate {U}{R} (When you cast this spell, copy it for each time you paid its replicate cost. You may choose new targets for the copies.)\n" +
        "Target creature gets +1/+0 and gains flying and first strike until end of turn."

    keywordAbility(KeywordAbility.replicate("{U}{R}"))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, creature) then
            Effects.GrantKeyword(Keyword.FLYING, creature) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "121"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c011b432-ec39-44c8-bf2a-1c3fec32a576.jpg"
    }
}
