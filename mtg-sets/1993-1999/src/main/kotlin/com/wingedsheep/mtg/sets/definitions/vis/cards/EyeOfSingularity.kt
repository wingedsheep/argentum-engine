package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EyeOfSingularity = card("Eye of Singularity") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "World Enchantment"
    oracleText = "When this enchantment enters, destroy each permanent with the same name as another permanent, " +
        "except for basic lands. They can't be regenerated.\n" +
        "Whenever a permanent other than a basic land enters, destroy all other permanents with that name. " +
        "They can't be regenerated."

    val nonbasic = GameObjectFilter.Permanent.nonbasic()

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DestroyAll(nonbasic.sharingNameWithPermanent(another = true), noRegenerate = true)
    }

    triggeredAbility {
        trigger = Triggers.a(nonbasic).enters()
        effect = Effects.DestroyAll(
            GameObjectFilter.Permanent.sharingNameWith(EffectTarget.TriggeringEntity),
            noRegenerate = true,
            excludeTriggering = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa84e4ad-738a-4d23-a84c-06c39ff4200b.jpg?1783947007"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2004-10-04", "If a permanent enters as a copy of another permanent, the permanent it is copying is destroyed and the copy stays on the battlefield.")
        ruling("2004-10-04", "Since phasing in does not cause enters abilities to trigger, it is possible to phase in a card which is already on the battlefield and not trigger this effect.")
    }
}
