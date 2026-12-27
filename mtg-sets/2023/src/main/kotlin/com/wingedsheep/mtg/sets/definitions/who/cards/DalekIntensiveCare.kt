package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DalekIntensiveCare = card("Dalek Intensive Care") {
    colorIdentity = ""
    typeLine = "Plane — The Dalek Asylum"
    oracleText = "When you planeswalk to Dalek Intensive Care and at the beginning of your upkeep, exile a non-Dalek creature you control. If you do, create a 3/3 black Dalek artifact creature token with menace. It gains haste until end of turn.\nWhenever chaos ensues, target Dalek you control deals damage equal to its power to target creature you don't control."

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.you.beginningOf(Step.UPKEEP))
        effect = Effects.Pipeline {
            val chosen = chooseExactly(1, gather(GameObjectFilter.Creature.youControl().notSubtype(Subtype("Dalek"))))
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            ifNotEmpty(exiled) {
                run(Effects.CreateToken(
                    power = 3, toughness = 3, count = 1,
                    colors = setOf(Color.BLACK), creatureTypes = setOf("Dalek"),
                    keywords = setOf(Keyword.MENACE), artifactToken = true,
                ))
                run(Effects.ForEachInCollection(
                    CollectionSlot.CreatedTokens,
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity),
                ))
            }
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val dalek = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Dalek").youControl()))
        val victim = target(TargetFilter(GameObjectFilter.Creature.youDontControl()))
        effect = Effects.DealDamage(DynamicAmounts.powerOf(dalek), victim, damageSource = dalek)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "577"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13dd9d2c-f1d3-4dbf-8101-e4fab9f42e40.jpg?1783914470"
    }
}
