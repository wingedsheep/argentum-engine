package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder

val AnUnearthlyChild = card("An Unearthly Child") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I, II, III — Reveal cards from the top of your library until you reveal a Doctor card, a card " +
        "with doctor's companion, or a Vehicle card. Put that card into your hand and the rest on the " +
        "bottom of your library in a random order."

    sagaChapter(1) {
        effect = Effects.Pipeline {
            val (match, seen) = gatherUntilMatch(
                GameObjectFilter.Any.withAnySubtype("Doctor", "Vehicle") or GameObjectFilter.Any.withStatePredicate(StatePredicate.HasDoctorsCompanion)
            )
            reveal(seen)
            toHand(match)
            toLibraryBottom(exclude(seen, match), order = CardOrder.Random)
        }
    }

    sagaChapter(2) {
        effect = Effects.Pipeline {
            val (match, seen) = gatherUntilMatch(
                GameObjectFilter.Any.withAnySubtype("Doctor", "Vehicle") or GameObjectFilter.Any.withStatePredicate(StatePredicate.HasDoctorsCompanion)
            )
            reveal(seen)
            toHand(match)
            toLibraryBottom(exclude(seen, match), order = CardOrder.Random)
        }
    }

    sagaChapter(3) {
        effect = Effects.Pipeline {
            val (match, seen) = gatherUntilMatch(
                GameObjectFilter.Any.withAnySubtype("Doctor", "Vehicle") or GameObjectFilter.Any.withStatePredicate(StatePredicate.HasDoctorsCompanion)
            )
            reveal(seen)
            toHand(match)
            toLibraryBottom(exclude(seen, match), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72b20b07-2983-4b5e-9351-b8d7a5bcd72a.jpg?1783914674"
    }
}
