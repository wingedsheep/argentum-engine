package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HideSeek = card("Hide // Seek") {
    colorIdentity = "BRW"
    layout = CardLayout.SPLIT

    face("Hide") {
        manaCost = "{R}{W}"
        typeLine = "Instant"
        oracleText = "Put target artifact or enchantment on the bottom of its owner's library."

        spell {
            val t = target(TargetFilter(GameObjectFilter.ArtifactOrEnchantment))
            effect = Effects.PutOnBottomOfLibrary(t)
        }
    }

    face("Seek") {
        manaCost = "{W}{B}"
        typeLine = "Instant"
        oracleText = "Search target opponent's library for a card and exile it. You gain life equal to its mana value. Then that player shuffles."

        spell {
            val t = target(Targets.Opponent)
            effect = Effects.Pipeline {
                val library = gather(CardSource.FromZone(Zone.LIBRARY, t.asPlayer), search = true)
                val card = chooseExactly(1, library, prompt = "Choose a card to exile")
                exile(card, owner = t.asPlayer)
                run(Effects.GainLife(DynamicAmounts.manaValueSumOf(card)))
                run(Effects.ShuffleLibrary(t))
                run(Effects.EmitLibrarySearched())
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac347ec8-4537-4cdf-aeff-44da1f7be01b.jpg?1783943386"
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
    }
}
