package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeepAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SplinteringWind = card("Splintering Wind") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{2}{G}: This enchantment deals 1 damage to target creature. Create a 1/1 green Splinter creature " +
        "token. It has flying and \"Cumulative upkeep {G}.\" When it leaves the battlefield, it deals 1 " +
        "damage to you and each creature you control. (At the beginning of its controller's upkeep, that " +
        "player puts an age counter on it, then sacrifices it unless they pay its upkeep cost for each age " +
        "counter on it.)"

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, creature) then Effects.CreateToken(
            power = 1, toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Splinter"),
            keywords = setOf(Keyword.FLYING, Keyword.CUMULATIVE_UPKEEP),
            triggeredAbilities = listOf(cumulativeUpkeepAbility(ManaCost.parse("{G}")))
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.leaves(),
                watchedTarget = EffectTarget.IterationEntity,
                expiry = DelayedTriggerExpiry.Never,
                fireOnce = true,
                effect = Effects.DealDamage(1, EffectTarget.Controller, damageSource = EffectTarget.TriggeringEntity) then
                    Effects.ForEachInGroup(
                        filter = GroupFilter.AllCreaturesYouControl,
                        effect = Effects.DealDamage(1, EffectTarget.IterationEntity, damageSource = EffectTarget.TriggeringEntity)
                    )
            )
        )
        description = "{2}{G}: This enchantment deals 1 damage to target creature. Create a 1/1 green Splinter " +
            "creature token with flying and cumulative upkeep {G}. When it leaves the battlefield, it deals 1 " +
            "damage to you and each creature you control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0afa94e5-fef6-4f3a-9196-d7aa6dd841c2.jpg?1783947168"
    }
}
