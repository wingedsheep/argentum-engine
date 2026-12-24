package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PatagiaViper = card("Patagia Viper") {
    manaCost = "{3}{G}"
    colorIdentity = "UG"
    typeLine = "Creature — Snake"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature enters, create two 1/1 green and blue Snake creature tokens.\n" +
        "When this creature enters, sacrifice it unless {U} was spent to cast it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = 2, power = 1, toughness = 1,
            colors = setOf(Color.GREEN, Color.BLUE),
            creatureTypes = setOf("Snake")
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.Not(Conditions.ManaSpentToCastIncludes(requiredBlue = 1))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78031831-f773-489f-b1c2-c8f5537f2286.jpg?1783943411"
        ruling("2006-05-01", "If this enters in a way other than announcing it as a spell, then the appropriate mana can't have been paid, and you'll have to sacrifice it.")
    }
}
