package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RegBarclayFidgetyFantasist = card("Reg Barclay, Fidgety Fantasist") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Artificer"
    power = 1
    toughness = 5
    oracleText = "Seek out — Whenever you draw your second card each turn, create a token that's a copy of another " +
        "target creature you control, except it isn't legendary, it's an Illusion artifact in addition to " +
        "its other types, and it has haste. Exile that token at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.CreateTokenCopyOfTarget(
            target = t, exileAtStep = Step.END,
            exceptions = CopyExceptions(
                removedSupertypes = setOf(Supertype.LEGENDARY),
                addedCardTypes = setOf(CardType.ARTIFACT),
                addedSubtypes = setOf(Subtype("Illusion")),
                addedKeywords = setOf(Keyword.HASTE)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Ryan Valle"
        flavorText = "A hero in his own mind."
        imageUri = "https://cards.scryfall.io/normal/front/6/6/663a6877-6963-4fa0-9d28-da6ecb4fd550.jpg?1793111791"
        ruling("2026-10-07", "Any \"When [this creature] enters\" abilities of the copied creature will trigger when the token enters. Any \"As [this creature] enters\" or \"[This creature] enters with\" abilities of the copied creature will also work.")
        ruling("2026-10-07", "The token created by Reg Barclay's ability copies exactly what was printed on the original creature and nothing else, with the listed exceptions (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2026-10-07", "If the copied creature is copying something else, then the token enters as whatever that creature copied, with the listed exceptions.")
        ruling("2026-10-07", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2026-10-07", "If the copied creature is a token, the token that's created copies the original characteristics of that token as stated by the effect that created that token, with the listed exceptions.")
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
