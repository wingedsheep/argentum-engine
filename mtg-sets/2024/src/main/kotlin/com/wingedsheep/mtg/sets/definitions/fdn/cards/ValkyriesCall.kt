package com.wingedsheep.mtg.sets.definitions.fdn.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Valkyrie's Call
 * {3}{W}{W}
 * Enchantment
 *
 * Whenever a nontoken, non-Angel creature you control dies, return that card to the
 * battlefield under its owner's control with a +1/+1 counter on it. It has flying and
 * is an Angel in addition to its other types.
 *
 * Modeled on the Vraska, the Silencer template: a filtered leaves-the-battlefield trigger
 * (`Triggers.<subject>.leaves(to, excludeTo, excludeSacrifice)` to [Zone.GRAVEYARD], ANY binding) whose filter restricts to
 * nontoken, non-Angel creatures the controller controls. [EffectTarget.TriggeringEntity] is
 * the dying card, now in the graveyard; [Effects.Move] returns it to the battlefield (under
 * its owner's control — the reanimation default) already an Angel, then a +1/+1 counter and
 * a [Duration.Permanent] grant of flying apply to that
 * returned object for as long as it remains on the battlefield (CR 611.2b — the effect has
 * no duration and modifies the object created by the resolution).
 */
val ValkyriesCall = card("Valkyrie's Call") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a nontoken, non-Angel creature you control dies, return that card to " +
        "the battlefield under its owner's control with a +1/+1 counter on it. It has flying and is " +
        "an Angel in addition to its other types."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().youControl().notSubtype(Subtype.ANGEL)).dies()
        // Return that card to the battlefield under its owner's control.
        effect = Effects.Move(
            EffectTarget.TriggeringEntity,
            Zone.BATTLEFIELD,
            // It ... is an Angel in addition to its other types.
            entersWith = EntersWithCharacteristics.adding(Subtype.ANGEL)
        ) then
            // ... with a +1/+1 counter on it.
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity) then
            // It has flying.
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.TriggeringEntity, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "27"
        artist = "Scott Murphy"
        flavorText = "\"Welcome, worthy one.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e1f1ff2-fa8f-4d38-b631-2d6e08e614c8.jpg?1782689241"
    }
}
