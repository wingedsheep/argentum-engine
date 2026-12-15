package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate

/**
 * Boom // Bust (PLC 112) — split-layout spell.
 *
 * Boom {1}{R} — Sorcery
 *   Destroy target land you control and target land you don't control.
 *
 * Bust {5}{R} — Sorcery
 *   Destroy all lands.
 *
 * Boom uses two separate single-target requirements, one per filter, so each is checked
 * independently on resolution: if one target becomes illegal, the other is still destroyed.
 */
val BoomBust = card("Boom // Bust") {
    layout = CardLayout.SPLIT
    colorIdentity = "R"

    face("Boom") {
        manaCost = "{1}{R}"
        typeLine = "Sorcery"
        oracleText = "Destroy target land you control and target land you don't control."

        spell {
            val yours = target(TargetFilter.LandYouControl)
            val theirs = target(
                TargetFilter(
                    GameObjectFilter.Land.withControllerPredicate(ControllerPredicate.Not(ControllerPredicate.ControlledByYou)),
                ),
            )
            effect = Effects.Destroy(yours) then Effects.Destroy(theirs)
        }
    }

    face("Bust") {
        manaCost = "{5}{R}"
        typeLine = "Sorcery"
        oracleText = "Destroy all lands."

        spell {
            effect = Effects.DestroyAll(GameObjectFilter.Land)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7ce986a4-5f82-4e7e-bef5-b49f05bf96a6.jpg?1783943145"
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2021-03-19", "If one of Boom's targets becomes an illegal target, the other is still destroyed.")
    }
}
