package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Justice = card("Justice") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you pay {W}{W}.\n" +
        "Whenever a red creature or spell deals damage, this enchantment deals that much damage to that " +
        "creature's or spell's controller."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana(ManaCost.parse("{W}{W}")),
            suffer = SacrificeSelfEffect
        )
    }

    triggeredAbility {
        trigger = Triggers.a(
            (GameObjectFilter.Creature or GameObjectFilter.InstantOrSorcery).withColor(Color.RED)
        ).dealsDamage()
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.ControllerOfDamageSource)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Ruth Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a6e0c8d-0fc1-4f52-8357-e550b0ac579a.jpg?1783947523"
        ruling("2004-10-04", "If a single source does damage to multiple targets at once, Justice will add up all the damage done and deal damage to the source’s controller at one time (not multiple separate damagings).")
        ruling("2004-10-04", "The damage done by Justice is done as a triggered ability, which is added to the stack just after the red creature or spell deals its damage.")
    }
}
