package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bloodlord of Vaasgoth
 * {3}{B}{B}
 * Creature — Vampire Warrior
 * 3/3
 *
 * Bloodthirst 3 (If an opponent was dealt damage this turn, this creature enters with three +1/+1
 * counters on it.)
 * Flying
 * Whenever you cast a Vampire creature spell, it gains bloodthirst 3.
 *
 * - Bloodthirst is [Patterns.Mechanic.bloodthirst]: a self-scoped enters-with-counters replacement
 *   gated on an opponent having been dealt damage this turn (life loss doesn't count).
 * - The cast trigger grants that same replacement to the Vampire spell while it is on the stack
 *   ([EffectTarget.TriggeringEntity]). The grant rides the spell into play (CR 400.7a) and is applied
 *   as the permanent's own, its condition judged as it enters — so the counters arrive even if
 *   Bloodlord has left by then, and a spell that already has bloodthirst gets both (ruling: they're
 *   cumulative). Only cast Vampire creature spells gain it; a Vampire put onto the battlefield, or a
 *   token, doesn't.
 */
val BloodlordOfVaasgoth = card("Bloodlord of Vaasgoth") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Warrior"
    power = 3
    toughness = 3
    oracleText = "Bloodthirst 3 (If an opponent was dealt damage this turn, this creature enters with " +
        "three +1/+1 counters on it.)\n" +
        "Flying\n" +
        "Whenever you cast a Vampire creature spell, it gains bloodthirst 3."

    replacementEffect(Patterns.Mechanic.bloodthirst(3))

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.withSubtype(Subtype.VAMPIRE))
        effect = Effects.GrantReplacementEffect(
            Patterns.Mechanic.bloodthirst(3),
            EffectTarget.TriggeringEntity,
            Duration.Permanent,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "82"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/125c5cff-d4e9-4655-9cc5-3ce21e577569.jpg?1783941086"
        ruling("2011-09-22", "Multiple instances of bloodthirst are cumulative. For example, if you control Bloodlord of Vaasgoth and cast a Vampire creature spell that already has bloodthirst 1, that Vampire will enter with four +1/+1 counters on it if an opponent has been dealt damage that turn.")
        ruling("2011-09-22", "A creature spell like Phantasmal Image that may enter as a copy of a creature is not a Vampire creature spell, even if you intend on copying a Vampire creature when that creature enters.")
        ruling("2011-09-22", "Vampire creatures you put directly onto the battlefield without casting them and Vampire creature tokens you put onto the battlefield will not gain bloodthirst 3 from Bloodlord of Vaasgoth.")
    }
}
