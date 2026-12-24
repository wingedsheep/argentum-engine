package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MalleableImpostor = card("Malleable Impostor") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "Flash\n" +
        "Flying\n" +
        "You may have this creature enter as a copy of a creature an opponent controls, except it's a " +
        "Faerie Shapeshifter in addition to its other types and it has flying."

    keywords(Keyword.FLASH, Keyword.FLYING)

    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature.opponentControls(),
            additionalSubtypes = listOf("Faerie", "Shapeshifter"),
            additionalKeywords = listOf(Keyword.FLYING)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Alessandra Pisano"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad0fc934-f49d-4607-a52b-aea5c1d5d342.jpg?1783914989"
        ruling("2023-09-01", "If the chosen permanent is a token, Malleable Impostor copies the original characteristics of that token as stated by the effect that put the token onto the battlefield, with the listed exceptions. Malleable Impostor does not become a token.")
        ruling("2023-09-01", "If the chosen permanent is copying something else (for example, if the chosen permanent is a Clone), then your Malleable Impostor enters the battlefield as whatever the chosen permanent copied, with the stated exceptions.")
        ruling("2023-09-01", "If the chosen permanent has {X} in its mana cost, X is 0.")
        ruling("2023-09-01", "If Malleable Impostor somehow enters the battlefield at the same time as another creature, Malleable Impostor can't become a copy of that creature. You may choose only a creature that's already on the battlefield.")
        ruling("2023-09-01", "You can choose not to copy anything. In that case, Malleable Impostor simply enters the battlefield as a 0/0 creature and is probably put into your graveyard immediately, unless something else is increasing its toughness to keep it alive.")
        ruling("2023-09-01", "Except for the listed exceptions, Malleable Impostor copies exactly what was printed on the original permanent and nothing more (unless that permanent is itself copying something or is a token; see below). It doesn't copy whether that permanent is tapped or untapped, whether it has any counters on it or Auras attached to it, or any noncopy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2023-09-01", "Any enters-the-battlefield abilities of the copied permanent will trigger when Malleable Impostor enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the chosen permanent will also work.")
    }
}
