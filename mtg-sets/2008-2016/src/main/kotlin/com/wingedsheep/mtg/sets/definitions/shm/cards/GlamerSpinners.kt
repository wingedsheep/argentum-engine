package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Glamer Spinners
 * {4}{W/U}
 * Creature — Faerie Wizard
 * 2/4
 * Flash
 * Flying
 * When this creature enters, attach all Auras enchanting target permanent to another permanent with
 * the same controller.
 *
 * Only the permanent losing its Auras is targeted; the receiver is chosen at resolution, must be
 * controlled by the target's controller, and must be one every Aura could enchant — otherwise none of
 * them move (rulings). [Effects.AttachAllToChosenHost] offers exactly those hosts.
 */
val GlamerSpinners = card("Glamer Spinners") {
    manaCost = "{4}{W/U}"
    typeLine = "Creature — Faerie Wizard"
    power = 2
    toughness = 4
    oracleText = "Flash\nFlying\nWhen this creature enters, attach all Auras enchanting target permanent to another permanent with the same controller."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Pipeline(
            descriptionOverride = "Attach all Auras enchanting target permanent to another permanent with the same controller"
        ) {
            val auras = gather(
                CardSource.AttachedTo(
                    host = permanent,
                    filter = GameObjectFilter.Enchantment.withSubtype(Subtype.AURA),
                )
            )
            run(
                Effects.AttachAllToChosenHost(
                    from = auras,
                    hostFilter = GameObjectFilter.Permanent.copy(
                        controllerPredicate = ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.TargetController)
                    ),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5cfc402e-8e84-4d47-9638-e94b12f3f667.jpg?1783942738"
    }
}
