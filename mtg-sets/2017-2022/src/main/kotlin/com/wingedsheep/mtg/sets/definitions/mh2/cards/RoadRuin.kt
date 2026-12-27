package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RoadRuin = card("Road // Ruin") {
    colorIdentity = "RG"
    layout = CardLayout.SPLIT

    face("Road") {
        manaCost = "{2}{G}"
        typeLine = "Instant"
        oracleText = "Search your library for a basic land card, put it onto the battlefield tapped, then shuffle."

        spell {
            effect = Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, 1, SearchDestination.BATTLEFIELD, entersTapped = true)
        }
    }

    face("Ruin") {
        manaCost = "{1}{R}{R}"
        typeLine = "Sorcery"
        oracleText = "Aftermath (Cast this spell only from your graveyard. Then exile it.)\n" +
            "Ruin deals damage to target creature equal to the number of lands you control."
        keywords(Keyword.AFTERMATH)

        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(DynamicAmounts.landsYouControl(), creature)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "212"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f336b4d4-9a84-4a87-a8ea-a83a842890ee.jpg?1783926810"
        ruling("2021-06-18", "While not on the stack, the characteristics of a split card are the combination of its two halves. For example, Road /// Ruin is a green and red card, it is both an instant card and a sorcery card, and its mana value is 6.")
        ruling("2021-06-18", "Each split card is a single card. For example, if you discard one, you've discarded one card, not two. If an effect counts the number of instant and sorcery cards in your graveyard, Road /// Ruin counts once, not twice.")
        ruling("2021-06-18", "Once you've started to cast a spell with aftermath from your graveyard, the card is immediately moved to the stack. Opponents can't try to stop the ability by exiling the card with another effect.")
        ruling("2021-06-18", "If another effect allows you to cast a split card with aftermath from any zone other than a graveyard, you can't cast the half with aftermath.")
        ruling("2021-06-18", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one, but not both.")
        ruling("2021-06-18", "A spell with aftermath cast from a graveyard will always be exiled afterward, whether it resolves, it's countered, or it leaves the stack in some other way.")
        ruling("2021-06-18", "If another effect allows you to cast a split card with aftermath from a graveyard, you may cast either half. If you cast the half that has aftermath, you'll exile the card if it would leave the stack.")
        ruling("2021-06-18", "All split cards have two card faces on a single card, and you put a split card onto the stack with only the half you're casting. The characteristics of the half you didn't cast are ignored while the spell is on the stack. For example, if an effect prevents you from casting red spells, you can cast Road, but not Ruin.")
        ruling("2021-06-18", "If you cast the first half of a split card with aftermath during your turn, you'll have priority immediately after it resolves. You can cast the half with aftermath from your graveyard before any player can take any other action if it's legal for you to do so.")
    }
}
