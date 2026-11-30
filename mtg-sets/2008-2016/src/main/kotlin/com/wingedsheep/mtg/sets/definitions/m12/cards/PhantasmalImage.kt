package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phantasmal Image — Magic 2012 #72 (the card's earliest printing)
 * {1}{U} · Creature — Illusion · 0/0
 *
 * You may have this creature enter as a copy of any creature on the battlefield, except it's an
 * Illusion in addition to its other types and it has "When this creature becomes the target of a
 * spell or ability, sacrifice it."
 *
 * Implementation: an optional [EntersAsCopy] whose [CopyExceptions] add the Illusion subtype and
 * the Phantasmal Bear sacrifice trigger. Both become copiable values of the copy, so a later clone of
 * the Image is an Illusion with the trigger too.
 */
val PhantasmalImage = card("Phantasmal Image") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any creature on the battlefield, " +
        "except it's an Illusion in addition to its other types and it has \"When this creature " +
        "becomes the target of a spell or ability, sacrifice it.\""

    val sacrificeWhenTargeted = grantedTriggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When this creature becomes the target of a spell or ability, sacrifice it."
    }
    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature,
            exceptions = CopyExceptions(
                addedSubtypes = setOf(Subtype.ILLUSION),
                addedTriggeredAbilities = listOf(sacrificeWhenTargeted),
            ),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98e7bf8f-dba7-4005-8cee-634c9153931d.jpg?1792506383"
    }
}
