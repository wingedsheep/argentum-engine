package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IceFloe = card("Ice Floe") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "You may choose not to untap this land during your untap step.\n" +
        "{T}: Tap target creature without flying that's attacking you. It doesn't untap during its " +
        "controller's untap step for as long as this land remains tapped."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter(
            GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller).withoutKeyword(Keyword.FLYING)
        ))
        effect = Effects.Tap(creature) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, creature, Duration.WhileSourceTapped())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "355"
        artist = "Jeff A. Menges"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85ce04fb-e687-41e0-ae9a-16a51df5d943.jpg?1783947452"
        ruling("2008-10-01", "You may target a tapped creature with Ice Floe’s activated ability.")
        ruling("2008-10-01", "The targeted creature is not removed from combat. Its attack will continue as normal.")
        ruling("2008-10-01", "If the ability resolves, then the creature gains flying later, Ice Floe’s effect will not end. (The ability checks whether the creature has flying only at the time you activate it and the time it resolves.)")
        ruling("2008-10-01", "If the affected creature is untapped by some other spell or ability, Ice Floe’s effect will not end. If you keep Ice Floe tapped, and that creature becomes tapped again, Ice Floe will continue to prevent it from being untapped during its controller’s untap step.")
        ruling("2008-10-01", "Ice Floe doesn’t track the creature’s controller. If the affected creature changes controllers, Ice Floe will prevent it from being untapped during its new controller’s untap step.")
        ruling("2008-10-01", "If Ice Floe untaps or leaves the battlefield, its effect will end. This has no immediate visible affect on the creature. (It doesn’t untap immediately, for example.) The creature will just untap as normal during its controller’s next untap step.")
    }
}
