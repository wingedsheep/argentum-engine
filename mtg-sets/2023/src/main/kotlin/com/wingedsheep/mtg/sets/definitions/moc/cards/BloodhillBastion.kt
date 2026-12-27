package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BloodhillBastion = card("Bloodhill Bastion") {
    colorIdentity = ""
    typeLine = "Plane — Equilor"
    oracleText = "Whenever a creature enters, it gains double strike and haste until end of turn.\nWhenever chaos ensues, exile target nontoken creature you control, then return it to the battlefield under your control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        val creature = EffectTarget.TriggeringEntity
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, creature) then
            Effects.GrantKeyword(Keyword.HASTE, creature)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        target(TargetFilter(GameObjectFilter.Creature.youControl().nontoken()))
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            exile(chosen, linkToSource = true)
            val returning = gather(CardSource.FromLinkedExile())
            move(returning, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Mark Hyzer"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9944763b-07b1-447d-b07c-b585ec00e883.jpg?1783917227"
        ruling("2012-06-01", "If a creature you've gained control of temporarily (because of Act of Treason, for example) is exiled and returns to the battlefield under your control, you will control that creature indefinitely.")
    }
}
