package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Precursor Golem — Scars of Mirrodin #194
 * {5} · Artifact Creature — Golem · 3/3
 *
 * When this creature enters, create two 3/3 colorless Golem artifact creature tokens.
 * Whenever a player casts an instant or sorcery spell that targets only a single Golem, that player
 * copies that spell for each other Golem that spell could target. Each copy targets a different one
 * of those Golems.
 *
 * The copy trigger is the Mirrorwing Dragon shape widened from "this creature" to "a single Golem":
 * [SpellCastPredicate.TargetsMatching] with `only = true` (every instance of "target" points at the
 * same Golem and nothing else — the Agony Warp ruling) on a trigger watching every seat, paid off
 * by [Effects.CopyForEachOtherPossibleTarget] (CR 707.10d). The candidate filter has no control
 * clause — any Golem on the battlefield, whoever controls it — and `copier = TriggeringPlayer`
 * makes the caster control every copy. Golems the spell couldn't target are skipped by the effect.
 */
val PrecursorGolem = card("Precursor Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, create two 3/3 colorless Golem artifact creature tokens.\n" +
        "Whenever a player casts an instant or sorcery spell that targets only a single Golem, that " +
        "player copies that spell for each other Golem that spell could target. Each copy targets a " +
        "different one of those Golems."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 3,
            toughness = 3,
            creatureTypes = setOf("Golem"),
            artifactToken = true,
            count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/c/7/c705b843-ca62-47bb-95dd-f303c60088bb.jpg?1783941680"
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(
            GameObjectFilter.InstantOrSorcery,
            requires = setOf(SpellCastPredicate.TargetsMatching(GameObjectFilter.Creature.withSubtype("Golem"), only = true))
        )
        effect = Effects.CopyForEachOtherPossibleTarget(
            candidates = GameObjectFilter.Creature.withSubtype("Golem"),
            copier = Player.TriggeringPlayer
        )
        description = "That player copies that spell for each other Golem that spell could target. " +
            "Each copy targets a different one of those Golems."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "194"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c4625ad-1c83-4095-a5a2-0fc9fa4dd5f2.jpg?1783941699"

        ruling("2011-01-01", "The second ability triggers whenever a player casts an instant or sorcery spell that targets only one Golem and no other object or player. That Golem can be Precursor Golem itself, one of the Golem tokens it created, or any other Golem. It doesn't matter who controls the Golem.")
        ruling("2011-01-01", "If an instant or sorcery spell has multiple targets, but it's targeting the same Golem with all of them (such as Agony Warp targeting the same Golem twice), Precursor Golem's last ability will trigger.")
        ruling("2011-01-01", "Any Golem that couldn't be targeted by the original spell (due to shroud, protection abilities, targeting restrictions, or any other reason) is just ignored by Precursor Golem's second ability.")
        ruling("2011-01-01", "The controller of the spell that caused Precursor Golem's second ability to trigger also controls all the copies. That player chooses the order the copies are put onto the stack. The original spell will be on the stack beneath those copies and will resolve last.")
        ruling("2011-01-01", "The copies that Precursor Golem's second ability creates are created on the stack, so they're not \"cast.\" Abilities that trigger when a player casts a spell (like Precursor Golem's second ability itself) won't trigger.")
        ruling("2011-01-01", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copies will have the same mode. Their controller can't choose a different one.")
        ruling("2011-01-01", "If the spell that's copied has an X whose value was determined as it was cast (like Fireball does), the copies have the same value of X.")
        ruling("2011-01-01", "The controller of a copy can't choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
    }
}
