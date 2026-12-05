package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Renegade Doppelganger {1}{U}
 * Creature — Shapeshifter
 * 0/1
 *
 * Whenever another creature you control enters, you may have this creature become a copy of that
 * creature until end of turn. (If it does, it loses this ability for the rest of the turn.)
 *
 * The copy is [Effects.EachPermanentBecomesCopyOfTarget] with the entering creature as
 * [EffectTarget.TriggeringEntity] (untargeted, so shroud/protection don't matter) and
 * `affected = Self`, for [Duration.EndOfTurn] — the Tilonalli's Skinshifter shape. The default
 * `CopySourceRead.PERMANENT` reads the creature live, or as it last existed on the battlefield if
 * it has already left, which is the ruling. Only copiable values change (layer 1): counters, damage
 * and noncopy effects on the Doppelganger keep applying, and the copy wears off at cleanup. No
 * exception keeps this ability, so a Doppelganger that copies loses it until the copy ends; several
 * simultaneous triggers each resolve in turn and the last one accepted wins.
 */
val RenegadeDoppelganger = card("Renegade Doppelganger") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 1
    oracleText = "Whenever another creature you control enters, you may have this creature become a copy " +
        "of that creature until end of turn. (If it does, it loses this ability for the rest of the turn.)"

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.May(
            Effects.EachPermanentBecomesCopyOfTarget(
                target = EffectTarget.TriggeringEntity,
                affected = EffectTarget.Self,
                duration = Duration.EndOfTurn,
            ),
            sourceRequiredZone = Zone.BATTLEFIELD,
            descriptionOverride = "Have Renegade Doppelganger become a copy of that creature until end of turn?",
        )
        description = "Whenever another creature you control enters, you may have this creature become a " +
            "copy of that creature until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "James Ryman"
        flavorText = "To truly know a creature, slither a mile in its tentacles."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6453040-38a3-4d3a-8e4b-51b72aa80186.jpg?1783941992"
        ruling(
            "2010-06-15",
            "If Renegade Doppelganger becomes a copy of another creature, that doesn't count as having a " +
                "creature enter. If it gains any \"enters\" triggered abilities, they won't do anything."
        )
        ruling(
            "2010-06-15",
            "During the cleanup step, Renegade Doppelganger's copy effect wears off, at the same time damage " +
                "marked on it is removed. It goes back to being a 0/1 Renegade Doppelganger with its ability."
        )
        ruling(
            "2010-06-15",
            "If multiple creatures enter under your control at the same time, the ability triggers once for " +
                "each of them. The last ability that resolves that you choose to use determines what it ends up " +
                "a copy of."
        )
        ruling(
            "2010-06-15",
            "Renegade Doppelganger can become a copy of the creature that entered even if that creature has " +
                "left the battlefield by the time the ability resolves; its last existence on the battlefield " +
                "is checked."
        )
        ruling("2010-06-15", "Renegade Doppelganger's ability isn't targeted. It can copy a creature with shroud or protection.")
    }
}
