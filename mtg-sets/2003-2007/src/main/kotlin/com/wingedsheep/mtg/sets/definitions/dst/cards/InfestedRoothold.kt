package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val InfestedRoothold = card("Infested Roothold") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 3
    oracleText = "Defender (This creature can't attack.)\n" +
        "Protection from artifacts\n" +
        "Whenever an opponent casts an artifact spell, you may create a 1/1 green Insect creature token."

    keywords(Keyword.DEFENDER)

    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Artifact")))

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Artifact)
        optional = true
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Insect")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9fc7bf3-fa3f-450a-875e-05a022794181.jpg?1783944435"
    }
}
