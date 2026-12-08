package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Minion Reflector
 * {5}
 * Artifact
 * Whenever a nontoken creature you control enters, you may pay {2}. If you do, create a token
 * that's a copy of that creature, except it has haste and "At the beginning of the end step,
 * sacrifice this permanent."
 *
 * Unlike Kiki-Jiki / Flameshadow Conjuring, both haste and the end-step trigger are "except"
 * clauses — copiable values (2008-10-01 ruling) — so they ride in [CopyExceptions] rather than a
 * grant or a one-shot delayed trigger: something that later copies the token has them too. The
 * trigger is a real "at the beginning of the end step" ability (every end step, like Ball
 * Lightning), not "the next end step", so a token that survives one end step (e.g. its trigger is
 * countered) is still sacrificed at the following one. The {2} is asked as the trigger resolves
 * (`MayPay`), and "that creature" is the triggering entity — last-known copiable values if it has
 * already left the battlefield.
 */
val MinionReflector = card("Minion Reflector") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a nontoken creature you control enters, you may pay {2}. If you do, create a " +
        "token that's a copy of that creature, except it has haste and \"At the beginning of the end step, " +
        "sacrifice this permanent.\""

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().youControl()).enters()
        effect = Effects.MayPay(
            ManaCost.parse("{2}"),
            Effects.CreateTokenCopyOfTarget(
                target = EffectTarget.TriggeringEntity,
                exceptions = CopyExceptions(
                    addedKeywords = setOf(Keyword.HASTE),
                    addedTriggeredAbilities = listOf(
                        grantedTriggeredAbility {
                            trigger = Triggers.anyPlayer.beginningOf(Step.END)
                            effect = SacrificeSelfEffect
                            description = "At the beginning of the end step, sacrifice this permanent."
                        }
                    ),
                ),
            )
        )
        description = "Whenever a nontoken creature you control enters, you may pay {2}. If you do, create a " +
            "token that's a copy of that creature, except it has haste and \"At the beginning of the end step, " +
            "sacrifice this permanent.\""
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "211"
        artist = "Mark Tedin"
        flavorText = "To crack a mirror is to provide an opening for the reflection to escape."
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d2a48f9-4f14-4d19-b3dc-3bf3fafac32d.jpg?1783942536"
        ruling(
            "2008-10-01",
            "As the token is created, it checks the printed values of the creature it's copying, as well as any " +
                "copy effects that have been applied to it. It won't copy counters on the creature, nor will it " +
                "copy other effects that have changed the creature's power, toughness, types, color, and so on."
        )
        ruling(
            "2008-10-01",
            "The copiable values of the token's characteristics are the same as the copiable values of the " +
                "characteristics of the creature it's copying, plus haste and \"At end of turn, sacrifice this " +
                "permanent.\" That means if something becomes a copy of the token, it will also have haste and it " +
                "will also have to be sacrificed at the end of the turn."
        )
        ruling(
            "2008-10-01",
            "If the creature that caused Minion Reflector's ability to trigger has already left the battlefield by " +
                "the time the ability resolves, you can still pay {2}. If you do, you'll still put a token onto the " +
                "battlefield. That token has the copiable values of the characteristics of that nontoken creature " +
                "as it last existed on the battlefield."
        )
    }
}
