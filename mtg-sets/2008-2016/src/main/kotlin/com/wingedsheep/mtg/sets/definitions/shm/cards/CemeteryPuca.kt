package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cemetery Puca — Shadowmoor #158 (canonical printing)
 * {1}{U/B}{U/B} · Creature — Shapeshifter · 1/2
 *
 * Whenever a creature dies, you may pay {1}. If you do, this creature becomes a copy of that
 * creature, except it has this ability.
 *
 * "That creature" is the permanent that died, not the card in the graveyard: the copy is
 * [CopySourceRead.PERMANENT] over the triggering entity, which reads the dead creature's
 * last-known copiable values — its printed values plus any copy effect it had (2008-05-01), and a
 * dead token's original characteristics even after the token has ceased to exist. Untargeted, so
 * shroud and protection don't stop it. `retainResolvingTriggeredAbility` is "except it has this
 * ability", so every later death can overwrite the copy again. The payment is the Customs Depot
 * `Effects.MayPay` shape: both the payment and the copy happen as the trigger resolves.
 */
val CemeteryPuca = card("Cemetery Puca") {
    manaCost = "{1}{U/B}{U/B}"
    typeLine = "Creature — Shapeshifter"
    power = 1
    toughness = 2
    oracleText = "Whenever a creature dies, you may pay {1}. If you do, this creature becomes a copy " +
        "of that creature, except it has this ability."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        effect = Effects.MayPay(
            ManaCost.parse("{1}"),
            Effects.EachPermanentBecomesCopyOfTarget(
                target = EffectTarget.TriggeringEntity,
                affected = EffectTarget.Self,
                sourceRead = CopySourceRead.PERMANENT,
                exceptions = CopyExceptions(retainResolvingTriggeredAbility = true),
            ),
        )
        description = "Whenever a creature dies, you may pay {1}. If you do, this creature becomes a " +
            "copy of that creature, except it has this ability."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Omar Rayyan"
        flavorText = "\"'Tis a strange creature indeed that chooses the vanquished over the victor.\"\n" +
            "—Awylla, elvish safewright"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eec3b06b-d8c5-459c-aae5-3e51059cfdf1.jpg?1783942733"
        ruling(
            "2008-05-01",
            "This effect has no duration. If you use the ability, Cemetery Puca will remain a copy of the " +
                "creature until it leaves the battlefield or you use the ability again. If it becomes a copy " +
                "of a different creature card, the new copy will overwrite the old copy."
        )
        ruling(
            "2008-05-01",
            "Cemetery Puca copies the printed values of the creature, plus any copy effects that have been " +
                "applied to it. It won't copy other effects that have changed the creature's power, toughness, " +
                "types, color, or so on. It also won't copy counters on the creature (it'll just retain the " +
                "counters it already has)."
        )
        ruling(
            "2008-05-01",
            "If Cemetery Puca becomes a copy of a token, it copies the original characteristics of that token " +
                "as stated by the effect that put it onto the battlefield. It does not become a token."
        )
        ruling(
            "2008-05-01",
            "Cemetery Puca's ability isn't targeted. It can copy a creature with shroud or protection."
        )
        ruling(
            "2008-05-01",
            "If multiple creatures are put into their owners' graveyards at the same time, Cemetery Puca's " +
                "ability will trigger once for each of those creatures. You choose the order that those " +
                "abilities will resolve. It's possible to pay {1}, have Cemetery Puca become a copy of " +
                "something, activate an activated ability of that creature, then pay {1} again, for example. " +
                "It will end up a copy of the last creature card paid for."
        )
    }
}
