package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lim-Dûl the Necromancer — Time Spiral #114
 * {5}{B}{B} · Legendary Creature — Human Wizard · 4/4 · Rare
 *
 * Whenever a creature an opponent controls dies, you may pay {1}{B}. If you do, return that card to
 * the battlefield under your control. If it's a creature, it's a Zombie in addition to its other
 * creature types.
 * {1}{B}: Regenerate target Zombie.
 *
 * The card is already a Zombie as it enters, and only when it enters as a creature: a land or
 * artifact that was merely animated when it died comes back as itself
 * ([EntersWithCharacteristics.onlyIf]). "Target Zombie" is any Zombie permanent, not just a creature.
 */
val LimDulTheNecromancer = card("Lim-Dûl the Necromancer") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Wizard"
    oracleText = "Whenever a creature an opponent controls dies, you may pay {1}{B}. If you do, return that card " +
        "to the battlefield under your control. If it's a creature, it's a Zombie in addition to its other " +
        "creature types.\n" +
        "{1}{B}: Regenerate target Zombie."
    power = 4
    toughness = 4

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).dies()
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{B}"),
            then = Effects.PutOntoBattlefieldFromGraveyard(
                EffectTarget.TriggeringEntity,
                underYourControl = true,
                entersWith = EntersWithCharacteristics.adding(Subtype.ZOMBIE, onlyIf = GameObjectFilter.Creature),
            ),
            subject = EffectTarget.TriggeringEntity,
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        val zombie = target(TargetFilter(GameObjectFilter.Permanent.withSubtype(Subtype.ZOMBIE)))
        effect = Effects.Regenerate(zombie)
        description = "{1}{B}: Regenerate target Zombie."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8a3cdfe-0289-474b-b9c4-07e8c6588ec5.jpg?1783943231"
    }
}
