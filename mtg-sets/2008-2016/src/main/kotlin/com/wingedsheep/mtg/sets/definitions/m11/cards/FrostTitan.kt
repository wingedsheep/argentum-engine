package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Frost Titan
 * {4}{U}{U}
 * Creature — Giant
 * 6/6
 *
 * Whenever this creature becomes the target of a spell or ability an opponent controls, counter
 * that spell or ability unless its controller pays {2}.
 * Whenever this creature enters or attacks, tap target permanent. It doesn't untap during its
 * controller's next untap step.
 *
 * - The first ability is the Diffusion Sliver trigger bound to itself (a trigger, not ward).
 * - "Enters **or** attacks" is two triggered abilities sharing one effect (the Inferno Titan
 *   shape); the tap-and-freeze is the Tamiyo, the Moon Sage +1 pair.
 */
val FrostTitan = card("Frost Titan") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Giant"
    power = 6
    toughness = 6
    oracleText = "Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter that spell or ability unless its controller pays {2}.\n" +
        "Whenever this creature enters or attacks, tap target permanent. It doesn't untap during its " +
        "controller's next untap step."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget(byOpponent = true)
        effect = Effects.CounterTargetingSourceUnlessPays(WardCost.Mana("{2}"))
        description = "Whenever this creature becomes the target of a spell or ability an opponent " +
            "controls, counter that spell or ability unless its controller pays {2}."
    }

    val freezeDescription = "Whenever this creature enters or attacks, tap target permanent. It " +
        "doesn't untap during its controller's next untap step."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Tap(permanent) then Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            permanent,
            Duration.UntilAfterAffectedControllersNextUntap(),
        )
        description = freezeDescription
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Tap(permanent) then Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            permanent,
            Duration.UntilAfterAffectedControllersNextUntap(),
        )
        description = freezeDescription
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "55"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/065addc8-c235-43cc-a54f-b582826e5df1.jpg?1783941826"
        ruling(
            "2010-08-15",
            "Frost Titan's first ability affects each spell (including Aura spells), activated ability, " +
                "and triggered ability that's controlled by an opponent and that Frost Titan becomes a target of.",
        )
        ruling(
            "2010-08-15",
            "You may target any permanent with Frost Titan's second ability. It's okay if that permanent " +
                "is already tapped.",
        )
        ruling(
            "2010-08-15",
            "If the permanent affected by Frost Titan's second ability is untapped at the time that " +
                "permanent's controller's next untap step begins, the last part of Frost Titan's second " +
                "ability has no effect.",
        )
        ruling(
            "2010-08-15",
            "If the permanent affected by Frost Titan's second ability changes controllers before its old " +
                "controller's next untap step, Frost Titan's second ability will prevent it from being " +
                "untapped during its new controller's next untap step.",
        )
    }
}
