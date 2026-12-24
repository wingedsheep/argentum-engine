package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

val CopyLand = card("Copy Land") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "You may have this enchantment enter as a copy of any land on the battlefield, except it's an " +
        "enchantment in addition to its other types."

    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Land,
            exceptions = CopyExceptions(addedCardTypes = setOf(CardType.ENCHANTMENT)),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Hristo D. Chukov"
        flavorText = "\"Most mortals are blissfully ignorant of the thin veil that separates their world from the Underworld.\"\n—Ephara"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3d44c0e-733b-4ad3-b45b-6a3b09c12fb0.jpg?1783911424"
        ruling("2024-06-07", "You can choose not to copy anything. In that case, Copy Land simply enters the battlefield as an enchantment with an irrelevant ability. We're sure you had your reasons.")
        ruling("2024-06-07", "In the unusual case where the chosen permanent has {X} in its mana cost, X is 0.")
        ruling("2024-06-07", "Copy Land copies exactly what was printed on the original permanent and nothing more, with the listed exception (unless that permanent is itself copying something or is a token; see below). It doesn't copy whether that permanent is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2024-06-07", "If the chosen permanent is copying something else (for example, if the chosen permanent is another Copy Land), then your Copy Land enters the battlefield as whatever the chosen permanent copied, with the listed exception.")
        ruling("2024-06-07", "If the chosen permanent is a token, Copy Land copies the original characteristics of that token as stated by the effect that created the token, with the listed exception. Copy Land does not become a token.")
        ruling("2024-06-07", "Any enters-the-battlefield abilities of the copied permanent will trigger when Copy Land enters the battlefield. Any \"as [this land] enters the battlefield\" or \"[this land] enters the battlefield with\" abilities of the chosen permanent will also work.")
        ruling("2024-06-07", "If Copy Land somehow enters the battlefield at the same time as another permanent, Copy Land can't become a copy of that permanent. You may choose only a permanent that's already on the battlefield.")
    }
}
