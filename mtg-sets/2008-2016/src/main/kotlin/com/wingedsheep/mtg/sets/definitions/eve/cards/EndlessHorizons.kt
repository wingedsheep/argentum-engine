package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Endless Horizons — Eventide #4 (canonical printing)
 * {3}{W} · Enchantment
 *
 * When this enchantment enters, search your library for any number of Plains cards, exile them,
 * then shuffle.
 * At the beginning of your upkeep, you may put a card you own exiled with this enchantment into
 * your hand.
 *
 * The ETB exiles the found Plains cards linked to this enchantment (CR 607 linked abilities), and
 * the upkeep trigger reads that same linked-exile pile. "A card you own" is an owner filter on the
 * choice, so a player who gains control of Endless Horizons gets the trigger but can't take the
 * original controller's Plains (2008-08-01 ruling). "You may" is an up-to-one choice.
 */
val EndlessHorizons = card("Endless Horizons") {
    manaCost = "{3}{W}"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, search your library for any number of Plains cards, " +
        "exile them, then shuffle.\n" +
        "At the beginning of your upkeep, you may put a card you own exiled with this enchantment " +
        "into your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(
                    Zone.LIBRARY,
                    Player.You,
                    GameObjectFilter.Any.withSubtype(Subtype.PLAINS)
                ),
                search = true
            )
            val found = chooseAnyNumber(
                from = searchable,
                prompt = "Search your library for any number of Plains cards to exile"
            )
            exile(found, linkToSource = true)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            val chosen = chooseUpTo(
                1,
                from = exiled,
                filter = GameObjectFilter.Any.ownedByYou(),
                prompt = "You may put a card you own exiled with Endless Horizons into your hand"
            )
            toHand(chosen)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Joshua Hagler"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32385604-dcff-41e4-97a5-fcf230033a87.jpg?1783942696"
        ruling(
            "2008-08-01",
            "If Endless Horizons leaves the battlefield, the remaining Plains cards stay exiled. If Endless " +
                "Horizons returns to the battlefield, it's a new object with no relation to its previous " +
                "existence. The previously exiled Plains cards will still stay exiled."
        )
        ruling(
            "2008-08-01",
            "If a different player gains control of Endless Horizons, its ability will trigger at the " +
                "beginning of that player's upkeep, but it won't do anything when it resolves."
        )
    }
}
