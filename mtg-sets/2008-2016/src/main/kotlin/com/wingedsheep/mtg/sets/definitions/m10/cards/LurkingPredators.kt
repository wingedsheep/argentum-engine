package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Lurking Predators
 * {4}{G}{G}
 * Enchantment
 * Whenever an opponent casts a spell, reveal the top card of your library. If it's a creature card,
 * put it onto the battlefield. Otherwise, you may put that card on the bottom of your library.
 *
 * Aid from the Cowl's reveal pipeline, with the battlefield half made mandatory: a plain
 * creature-filtered [filterSplit][com.wingedsheep.sdk.dsl.PipelineBuilder.filterSplit] instead of an
 * up-to-one choice. Only a non-creature card is offered for the bottom; an unchosen one stays on top.
 */
val LurkingPredators = card("Lurking Predators") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a spell, reveal the top card of your library. If it's a creature " +
        "card, put it onto the battlefield. Otherwise, you may put that card on the bottom of your library."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(1), revealed = true)
            val (creature, nonCreature) = filterSplit(revealed, GameObjectFilter.Creature)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            val toBottom = chooseUpTo(
                1,
                from = nonCreature,
                selectedLabel = "Put on bottom",
                remainderLabel = "Leave on top"
            )
            toLibraryBottom(toBottom, order = CardOrder.Preserve)
        }
        description = "Whenever an opponent casts a spell, reveal the top card of your library. If it's a " +
            "creature card, put it onto the battlefield. Otherwise, you may put that card on the bottom of " +
            "your library."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "190"
        artist = "Mike Bierek"
        flavorText = "All are prey to the eyes of the wild."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e864c824-89a1-41f6-9481-83b2284471e0.jpg?1783942361"
        ruling("2009-10-01", "If an opponent casts a spell, this ability triggers and is put on the stack on top of that spell. This ability will resolve (meaning that a revealed creature card will enter) before the spell resolves.")
        ruling("2009-10-01", "You must put the revealed card onto the battlefield if it's a creature card. If it's not a creature card and you don't put it on the bottom of your library, it stops being revealed and simply remains on top of your library.")
        ruling("2009-10-01", "A \"creature card\" is any card with the type creature, even if it has other types such as artifact, enchantment, or land. Older cards of type summon are also creature cards.")
    }
}
