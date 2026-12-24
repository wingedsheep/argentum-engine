package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val QuantumMisalignment = card("Quantum Misalignment") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Create a token that's a copy of target creature you control, except it isn't legendary.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your " +
        "next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.CreateTokenCopyOfTarget(t, exceptions = CopyExceptions(removedSupertypes = setOf(Supertype.LEGENDARY)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ceba3080-4e10-46b3-887c-e2d45581962b.jpg?1783914666"
        ruling("2023-10-13", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2023-10-13", "If the copied creature is copying something else (for example, if the copied creature is an Evil Twin), then the token enters the battlefield as whatever that creature copied.")
        ruling("2023-10-13", "If the copied creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2023-10-13", "If the copied creature is a token, the token that's created copies the original characteristics of that token as stated by the effect that created the token.")
        ruling("2023-10-13", "The token copies exactly what was printed on the original creature and nothing else (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
    }
}
