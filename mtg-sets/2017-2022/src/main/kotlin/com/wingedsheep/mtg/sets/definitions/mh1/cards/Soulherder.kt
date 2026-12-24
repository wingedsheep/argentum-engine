package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Soulherder = card("Soulherder") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Whenever a creature is exiled from the battlefield, put a +1/+1 counter on this creature.\n" +
        "At the beginning of your end step, you may exile another target creature you control, then return " +
        "that card to the battlefield under its owner's control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).leaves(to = Zone.EXILE)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val creature = target(TargetFilter.CreatureYouControl.other())
        optional = true
        effect = Effects.Move(creature, Zone.EXILE) then Effects.Move(creature, Zone.BATTLEFIELD, fromZone = Zone.EXILE)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "214"
        artist = "Seb McKinnon"
        flavorText = "It watches over every absence."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea23111b-ccc1-4d5c-a9d2-9db14c728820.jpg?1783933079"
        ruling("2019-06-14", "If any other abilities you control trigger at the beginning of your end step, you choose the targets for all of them as they’re put onto the stack, and you choose the order they’re put onto the stack. For example, this means that you could exile a creature put onto the battlefield by an unearth ability (and then unearth’s delayed triggered ability won’t exile that creature), but you can’t target a creature that will be returned to the battlefield by another ability during your end step (such as Astral Drift’s delayed triggered ability).")
        ruling("2019-06-14", "Once the exiled creature returns, it’s considered a new object with no relation to the object that it was. Auras attached to the exiled creature will be put into their owners’ graveyards. Equipment attached to the exiled creature will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist.")
        ruling("2019-06-14", "If a token is exiled this way, it will cease to exist and won’t return to the battlefield.")
        ruling("2019-06-14", "If a creature is exiled but ends up in another zone (most likely because it’s a player’s commander in the Commander variant), Soulherder’s first ability triggers.")
    }
}
