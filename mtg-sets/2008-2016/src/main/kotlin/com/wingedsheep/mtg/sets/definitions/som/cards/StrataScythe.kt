package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Strata Scythe
 * {3}
 * Artifact — Equipment
 *
 * Imprint — When this Equipment enters, search your library for a land card, exile it, then shuffle.
 * Equipped creature gets +1/+1 for each land on the battlefield with the same name as the exiled card.
 * Equip {3}
 *
 * The imprint is [com.wingedsheep.mtg.sets.definitions.m11.cards.HoardingDragon]'s search-and-exile
 * pipeline with `linkToSource = true`, so the found land lands in the Scythe's linked-exile pile.
 * The search is mandatory but may find nothing (CR 701.23b), hence `chooseUpTo(1)`; an empty pile
 * matches no name and the bonus is +0.
 *
 * The bonus is a Layer 7c [GrantDynamicStats] over a battlefield count across **every** player
 * (the ruling: all lands, not just yours) filtered by `sharingNameWithLinkedExile()` — Circu's
 * name predicate, read against the Scythe's own pile because the projection evaluates the amount
 * with the Equipment as its source.
 */
val StrataScythe = card("Strata Scythe") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Imprint — When this Equipment enters, search your library for a land card, exile it, then shuffle.\n" +
        "Equipped creature gets +1/+1 for each land on the battlefield with the same name as the exiled card.\n" +
        "Equip {3}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Land),
                search = true
            )
            val found = chooseUpTo(1, from = searchable, prompt = "Search for a land card to exile")
            exile(found, linkToSource = true)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    staticAbility {
        val sameNamedLands = DynamicAmounts.battlefield(
            Player.Each,
            GameObjectFilter.Land.sharingNameWithLinkedExile()
        ).count()
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = sameNamedLands,
            toughnessBonus = sameNamedLands
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "206"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f2cb906-3748-4675-89b3-bde2f9a8444a.jpg?1783941696"
        ruling(
            "2011-01-01",
            "The bonus counts all lands on the battlefield with the same name as the exiled card, not just lands you control."
        )
    }
}
