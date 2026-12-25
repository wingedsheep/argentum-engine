package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.FaceDownLookScope
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AbstractPerformance = card("Abstract Performance") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exile the top four cards of your library in a face-down pile, then exile the top four cards of " +
        "your library in a face-up pile. An opponent chooses one of those piles. Put that pile into your " +
        "graveyard. Look at the cards in the other pile. You may cast a spell from among them without " +
        "paying its mana cost. Put the rest into your hand."

    spell {
        effect = Effects.Pipeline {
            val hidden = gather(CardSource.TopOfLibrary(4), lookAudience = LookAudience.None)
            exile(hidden, faceDown = FaceDownMode.HIDDEN)
            val visible = gather(CardSource.TopOfLibrary(4))
            exile(visible)
            val (discarded, kept) = choosePile(
                hidden, visible, "Face-down pile", "Face-up pile",
                chooser = Chooser.Opponent, prompt = "Choose a pile to put into the graveyard"
            )
            toGraveyard(discarded)
            // The controller may inspect the hidden cards only if the opponent left that pile.
            run(Effects.ForEachInCollection(
                filter(kept, GameObjectFilter.Any.faceDown()),
                Effects.LookAtFaceDown(EffectTarget.IterationEntity, FaceDownLookScope.SINGLE_TARGET)
            ))
            castOneForFree(kept, GameObjectFilter.Nonland, showAllCards = true)
            toHand(filter(kept, GameObjectFilter.Any.currentlyIn(Zone.EXILE)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Alessandra Pisano"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2795c812-0850-4405-b968-b624deaccd55.jpg?1783903863"
        ruling("2026-03-20", "If the spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2026-03-20", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the spell.")
        ruling("2026-03-20", "You cast the spell while Abstract Performance is resolving and still on the stack. You can't wait to cast it later in the turn. Timing restrictions based on its types are ignored.")
        ruling("2026-03-20", "You can't look at the cards in the face-down pile until you're instructed to do so or until they're moved to the graveyard (at which point they'll be face up).")
        ruling("2026-03-20", "If you have fewer than eight cards in your library, the second pile will be smaller than the first. If you have fewer than five cards in your library, only the face-down pile will have cards in it at all, and the second pile will be empty. In that case, your opponent will probably choose to put the pile with cards in it into your graveyard.")
        ruling("2026-03-20", "You choose which opponent chooses the pile while resolving Abstract Performance.")
    }
}
