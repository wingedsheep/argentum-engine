package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HateMirage = card("Hate Mirage") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose up to two target creatures you don't control. For each of those creatures, create a token " +
        "that's a copy of that creature. Those tokens gain haste. Exile them at the beginning of the next " +
        "end step."

    spell {
        targets(TargetFilter.Creature.youDontControl(), count = 2, optional = true)
        effect = Effects.ForEachTarget(
            Effects.CreateTokenCopyOfTarget(EffectTarget.ContextTarget(0), exileAtStep = Step.END),
            Effects.ForEachInCollection(
                CollectionSlot.CreatedTokens,
                Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent),
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Tomasz Jedruszek"
        flavorText = "A trick of the light, though momentary, can still be deadly."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e58b2ad-0c5e-468e-983a-45d412454a67.jpg?1783932806"
        ruling("2019-08-23", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the creature will also work.")
        ruling("2019-08-23", "If the copied creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2019-08-23", "If the copied creature is copying something else (for example, if Volrath, the Shapestealer is having its own shape stolen by Hate Mirage), then the token enters the battlefield as whatever that creature copied.")
        ruling("2019-08-23", "If the copied creature is a token, the token that's created copies the original characteristics of that token as stated by the effect that created the token.")
        ruling("2019-08-23", "Each token gains haste after it has been created. If something copies one of these tokens, the copy won't have haste, and you won't exile it at the beginning of the next end step.")
        ruling("2019-08-23", "If one of the two target creatures become illegal, you create one token that's a copy of the one that's still a legal target. You don't create two tokens.")
        ruling("2019-08-23", "Each token copies exactly what was printed on the original creature and nothing else (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
    }
}
