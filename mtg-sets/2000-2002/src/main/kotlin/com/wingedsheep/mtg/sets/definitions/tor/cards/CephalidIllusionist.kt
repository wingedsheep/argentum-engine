package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cephalid Illusionist — Torment #28
 * {1}{U} · Creature — Octopus Wizard · 1/1
 *
 * Whenever this creature becomes the target of a spell or ability, mill three cards.
 * {2}{U}, {T}: Prevent all combat damage that would be dealt to and dealt by target creature you
 * control this turn.
 *
 * It can target itself with its own ability, which triggers the mill.
 */
val CephalidIllusionist = card("Cephalid Illusionist") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Octopus Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes the target of a spell or ability, mill three cards.\n" +
        "{2}{U}, {T}: Prevent all combat damage that would be dealt to and dealt by target creature " +
        "you control this turn."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Patterns.Library.mill(3)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.PreventCombatDamageToAndBy(creature)
        description = "{2}{U}, {T}: Prevent all combat damage that would be dealt to and dealt by target " +
            "creature you control this turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dceb8cf5-b31a-400e-aea5-ad0c3552d697.jpg?1783945165"
    }
}
