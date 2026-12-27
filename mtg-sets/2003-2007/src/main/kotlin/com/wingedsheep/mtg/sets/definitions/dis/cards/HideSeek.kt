package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HideSeek = card("Hide // Seek") {
    colorIdentity = "WBR"

    layout = CardLayout.SPLIT

    face("Hide") {
        manaCost = "{R}{W}"
        typeLine = "Instant"
        oracleText = "Put target artifact or enchantment on the bottom of its owner's library."

        spell {
            effect = Effects.PutOnBottomOfLibrary(target(TargetFilter.ArtifactOrEnchantment))
        }
    }

    face("Seek") {
        manaCost = "{W}{B}"
        typeLine = "Instant"
        oracleText = "Search target opponent's library for a card and exile it. You gain life equal to its " +
            "mana value. Then that player shuffles."

        spell {
            val opponent = target(Targets.Opponent)
            effect = Effects.Pipeline {
                val library = gather(CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer), search = true)
                val found = chooseExactly(1, from = library, prompt = "Search your opponent's library for a card to exile")
                move(found, CardDestination.ToZone(Zone.EXILE, opponent.asPlayer))
                run(Effects.GainLife(DynamicAmounts.manaValueOf(found)))
                run(Effects.ShuffleLibrary(opponent))
                run(Effects.EmitLibrarySearched())
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac347ec8-4537-4cdf-aeff-44da1f7be01b.jpg?1783943386"
    }
}
