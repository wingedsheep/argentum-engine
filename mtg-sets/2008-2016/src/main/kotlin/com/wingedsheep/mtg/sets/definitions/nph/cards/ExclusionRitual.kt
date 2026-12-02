package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Exclusion Ritual — New Phyrexia #10
 * {4}{W}{W} · Enchantment · Uncommon
 *
 * Imprint — When this enchantment enters, exile target nonland permanent.
 * Players can't cast spells with the same name as the exiled card.
 *
 * Modelling notes:
 * - The imprint and the prohibition are a linked pair (CR 607): [Effects.ExileLinkedToSource]
 *   files the exiled card against this enchantment, and the static reads that pile through
 *   `sharingNameWithLinkedExile()` — the Circu, Dimir Lobotomist predicate. Imprint exiles exactly
 *   one card, so "the exiled card" and "a card in the pile" are the same thing here.
 * - "Players" is everyone, the controller included — [Player.Each], not Circu's `EachOpponent`.
 * - The linked-exile lookup only counts cards still in exile, which is the ruling "if the exiled
 *   card somehow leaves exile, the last ability will no longer have any effect" (and the
 *   Commander ruling about a commander moved to the command zone). An exiled token ceases to
 *   exist and likewise locks nothing.
 */
val ExclusionRitual = card("Exclusion Ritual") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Imprint — When this enchantment enters, exile target nonland permanent.\n" +
        "Players can't cast spells with the same name as the exiled card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(TargetFilter.NonlandPermanent)
        effect = Effects.ExileLinkedToSource(permanent)
        description = "Imprint — When this enchantment enters, exile target nonland permanent."
    }

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            spellFilter = GameObjectFilter.Any.sharingNameWithLinkedExile()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e3b826a-7349-45ae-89bf-675fea7ce8e3.jpg?1783941327"

        ruling(
            "2011-06-01",
            "If the exiled card somehow leaves exile, the last ability will no longer have any effect."
        )
        ruling(
            "2011-06-01",
            "In a Commander game, a player may put their commander in the command zone once " +
                "exclusion ritual's triggered ability has finished resolving. If this happens, " +
                "Exclusion Ritual's last ability will have no effect."
        )
    }
}
