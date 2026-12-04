package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private const val VENSER_EMBLEM = "Whenever you cast a spell, exile target permanent."

/**
 * Venser, the Sojourner - {3}{W}{U}
 * Legendary Planeswalker — Venser
 * Starting Loyalty: 3
 *
 * +2: Exile target permanent you own. Return it to the battlefield under your control at the
 * beginning of the next end step.
 * −1: Creatures can't be blocked this turn.
 * −8: You get an emblem with "Whenever you cast a spell, exile target permanent."
 *
 * The +2 is Glimmerpoint Stag's blink narrowed to permanents you own (including one an opponent
 * controls) and returning under the ability's controller. The delayed trigger stands on its own,
 * so the card comes back even if Venser has left the battlefield; an exiled token ceases to exist
 * and has nothing to return. The −1 is a group "can't be blocked" rule that isn't locked in
 * (CR 611.2c): it covers every creature, either side's, including ones that arrive later this
 * turn. The emblem is a global triggered ability with the colorless emblem as its source.
 */
val VenserTheSojourner = card("Venser, the Sojourner") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Planeswalker — Venser"
    startingLoyalty = 3
    oracleText = "+2: Exile target permanent you own. Return it to the battlefield under your control " +
        "at the beginning of the next end step.\n" +
        "−1: Creatures can't be blocked this turn.\n" +
        "−8: You get an emblem with \"$VENSER_EMBLEM\""

    // +2: Exile target permanent you own. Return it under your control at the beginning of the next end step.
    loyaltyAbility(+2) {
        val permanent = target(TargetFilter(GameObjectFilter.Permanent.ownedByYou()))
        effect = Effects.Exile(permanent) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(permanent, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller)
            )
        description = "Exile target permanent you own. Return it to the battlefield under your control " +
            "at the beginning of the next end step."
    }

    // −1: Creatures can't be blocked this turn.
    loyaltyAbility(-1) {
        effect = Effects.CantBeBlockedGroup(GroupFilter.AllCreatures)
    }

    // −8: You get an emblem with "Whenever you cast a spell, exile target permanent."
    loyaltyAbility(-8) {
        effect = Effects.CreateGlobalTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.you.casts()
                val permanent = target(TargetFilter.Permanent)
                effect = Effects.Exile(permanent)
                description = VENSER_EMBLEM
            },
            emblem = true,
            descriptionOverride = VENSER_EMBLEM
        )
        description = "You get an emblem with \"$VENSER_EMBLEM\""
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "135"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d48d62e-5c1f-464c-aa81-8a5d2690f48e.jpg?1783941714"
        ruling("2011-01-01", "The first ability can target any permanent you own, including those another player controls.")
        ruling("2011-01-01", "If the first ability exiles a token, that token will cease to exist. It won't return to the battlefield.")
        ruling("2011-01-01", "A permanent exiled by the first ability will return to the battlefield under your control at the beginning of the next end step even if you no longer control Venser at that time.")
        ruling("2011-01-01", "Venser's second ability doesn't lock in what it applies to. That's because the effect states a true thing about creatures, but doesn't actually change the characteristics of those creatures. As a result, all creatures can't be blocked that turn, including creatures you don't control, creatures that weren't on the battlefield at the time the ability resolved, and creatures that have lost all abilities.")
        ruling("2011-01-01", "Venser's last ability creates an emblem with a triggered ability. The emblem is the source of the triggered ability. Because emblems are colorless, you can target permanents with protection from white or from blue, for example, with the triggered ability.")
        ruling("2011-01-01", "Whenever you cast a spell, the emblem's ability triggers and goes on the stack on top of it. It will resolve before the spell does.")
        ruling("2011-01-01", "If you control more than one such emblem, each one's ability will trigger separately whenever you cast a spell.")
    }
}
