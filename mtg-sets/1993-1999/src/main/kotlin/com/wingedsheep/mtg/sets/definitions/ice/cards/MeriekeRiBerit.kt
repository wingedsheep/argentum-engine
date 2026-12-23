package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MeriekeRiBerit = card("Merieke Ri Berit") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human"
    power = 1
    toughness = 1
    oracleText = "Merieke Ri Berit doesn't untap during your untap step.\n" +
        "{T}: Gain control of target creature for as long as you control Merieke Ri Berit. When Merieke Ri " +
        "Berit leaves the battlefield or becomes untapped, destroy that creature. It can't be regenerated."

    flags(AbilityFlag.DOESNT_UNTAP)

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.GainControl(creature, Duration.WhileYouControlSource()) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.or(Triggers.self.leaves(), Triggers.self.becomesUntapped()),
                watchedTarget = EffectTarget.Self,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.Never,
                effect = Effects.Destroy(creature, noRegenerate = true)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "297"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bf47c0a-5c17-47d0-b663-becff62fbdf8.jpg?1783947465"
        ruling("2006-09-25", "If Merieke becomes untapped, its “destroy” ability will trigger, but you won’t lose control of the creature you took before it’s destroyed.")
        ruling("2006-09-25", "If another player takes control of Merieke, you will immediately lose control of the creature you took, but Merieke’s “destroy” ability won’t trigger. The affected creature will go back under the control of the appropriate player.")
        ruling("2006-09-25", "If Merieke leaves the battlefield, you will immediately lose control of the creature you took and Merieke’s “destroy” ability will trigger. The affected creature will go back under the control of the appropriate player, then it will be destroyed.")
    }
}
