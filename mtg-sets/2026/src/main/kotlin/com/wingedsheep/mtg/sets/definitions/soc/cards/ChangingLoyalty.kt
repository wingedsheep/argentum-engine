package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Changing Loyalty — Secrets of Strixhaven Commander #23 (earliest printing)
 * {1}{B} · Enchantment — Aura
 *
 * Flash
 * Replicate {2}
 * Enchant creature
 * When enchanted creature dies, return it to the battlefield under your control.
 *
 * - Replicate copies an Aura *spell*: each copy may choose a new creature to enchant (the enchant
 *   target is among the spell's target requirements) and resolves into a token Aura (CR 707.10f).
 * - The dies trigger is Unhallowed Pact's: "you" is the Aura's controller, and the creature is
 *   gathered by its triggering reference, so a token or a card that already left the graveyard
 *   returns nothing (CR 400.7).
 */
val ChangingLoyalty = card("Changing Loyalty") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Replicate {2} (When you cast this spell, copy it for each time you paid its replicate cost. " +
        "You may choose new targets for the copies. Copies become tokens.)\n" +
        "Enchant creature\n" +
        "When enchanted creature dies, return it to the battlefield under your control."

    keywords(Keyword.FLASH)
    keywordAbility(KeywordAbility.replicate("{2}"))

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.Pipeline {
            val deadCreature = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            move(deadCreature, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Nino Vecia"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c2e30d4-98ab-46a7-87ab-1c36c43ab34a.jpg?1783903859"
        ruling(
            "2026-03-20",
            "As the replicate triggered ability resolves, you'll copy Changing Loyalty for each time you " +
                "paid its replicate cost, even if the original spell is no longer on the stack at that time " +
                "(perhaps because it was countered)."
        )
        ruling(
            "2026-03-20",
            "The copies that replicate creates are created on the stack, so they're not \"cast.\" " +
                "Abilities that trigger when a player casts a spell won't trigger."
        )
    }
}
