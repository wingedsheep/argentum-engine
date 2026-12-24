package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SongbirdsBlessing = card("Songbirds' Blessing") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature attacks, reveal cards from the top of your library until you reveal " +
        "an Aura card. You may put that card onto the battlefield. If you don't, put it into your hand. " +
        "Put the rest on the bottom of your library in a random order."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.Pipeline {
            val (aura, seen) = gatherUntilMatch(GameObjectFilter.Enchantment.withSubtype("Aura"))
            reveal(seen)
            val chosen = chooseUpTo(1, aura, prompt = "Put this Aura onto the battlefield?")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            // An Aura with no legal host also stays in the library until this step.
            toHand(filter(aura, GameObjectFilter.Any.currentlyIn(Zone.LIBRARY)))
            toLibraryBottom(exclude(seen, aura), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Eelis Kyttanen"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f19d737-97dc-4b58-9c6b-be2a40c098ff.jpg?1783914989"
        ruling("2023-09-01", "If you put an Aura card onto the battlefield with Songbirds' Blessing's triggered ability, you choose what it will enchant as it enters the battlefield. An Aura put onto the battlefield this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. If the Aura can't legally be attached to anything, you won't be able to put it onto the battlefield, and it will be put into your hand by the next part of the effect.")
    }
}
