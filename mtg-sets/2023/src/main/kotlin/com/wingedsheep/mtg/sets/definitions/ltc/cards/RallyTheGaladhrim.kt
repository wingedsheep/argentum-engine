package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RallyTheGaladhrim = card("Rally the Galadhrim") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Sorcery"
    oracleText = "Create a token that's a copy of target creature you control.\n" +
        "Conspire (As you cast this spell, you may tap two untapped creatures you control that share a " +
        "color with it. When you do, copy it and you may choose a new target for the copy.)"

    keywordAbility(KeywordAbility.Conspire)

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "499"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/009a2276-0014-45c2-90b7-064594009780.jpg?1783914199"
        ruling("2023-11-03", "Conspire represents both an additional cost and a triggered ability that triggers when you cast the spell if you paid that cost.")
        ruling("2023-11-03", "Each creature you tap for conspire must share a color with Rally the Galadhrim For example, you could tap two green creatures, two blue creatures, or one of each. For either or both of the creatures, you may tap a multicolored creature that's green and/or blue, and possibly other colors as well.")
        ruling("2023-11-03", "If a spell with conspire has targets, you may choose new targets for the copy.")
        ruling("2023-11-03", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied creature will also work.")
        ruling("2023-11-03", "The triggered ability that creates the copy can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
        ruling("2023-11-03", "If the copied creature is a token, the token that's created copies the original characteristics of that token as stated by the effect that created that token.")
        ruling("2023-11-03", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied.")
        ruling("2023-11-03", "The token copies exactly what was printed on the original creature and nothing else (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2023-11-03", "The copy that conspire creates is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2023-11-03", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2023-11-03", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with conspire won't affect the copy, and vice versa.")
    }
}
