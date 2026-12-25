package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val VirtualAssistant = card("Virtual Assistant") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Illusion Advisor"
    power = 3
    toughness = 3
    oracleText = "Defender\n" +
        "Whenever you cast a spell using teamwork, create a 1/1 colorless Robot Hero artifact creature " +
        "token with flying."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.UsedTeamwork))
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Robot", "Hero"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "643"
        artist = "Rafater"
        flavorText = "\"This new suit has some interesting possibilities, Mister Stark.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89d43d64-eb3b-4152-90f7-2fca851499c6.jpg?1783903067"
    }
}
