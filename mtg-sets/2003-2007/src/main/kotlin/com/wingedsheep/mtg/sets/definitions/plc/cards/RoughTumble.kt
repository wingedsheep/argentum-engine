package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Rough // Tumble (PLC 114) — split-layout spell.
 *
 * Rough {1}{R} — Sorcery
 *   Rough deals 2 damage to each creature without flying.
 *
 * Tumble {5}{R} — Sorcery
 *   Tumble deals 6 damage to each creature with flying.
 *
 * Both halves are the Earthquake/Hurricane sweeper iteration over a flying-keyword group filter.
 */
val RoughTumble = card("Rough // Tumble") {
    layout = CardLayout.SPLIT
    colorIdentity = "R"

    face("Rough") {
        manaCost = "{1}{R}"
        typeLine = "Sorcery"
        oracleText = "Rough deals 2 damage to each creature without flying."

        spell {
            effect = Patterns.Group.dealDamageToAll(2, GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING))
        }
    }

    face("Tumble") {
        manaCost = "{5}{R}"
        typeLine = "Sorcery"
        oracleText = "Tumble deals 6 damage to each creature with flying."

        spell {
            effect = Patterns.Group.dealDamageToAll(6, GroupFilter.AllCreatures.withKeyword(Keyword.FLYING))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c93c9a0-53eb-44cc-bd79-8103774bfd4c.jpg?1783943145"
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
    }
}
