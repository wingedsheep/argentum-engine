package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JudgmentOfAlexander = card("Judgment of Alexander") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage that would be dealt to you this turn by sources your opponents control. " +
        "Whenever damage from a creature is prevented this way, each commander creature you control deals " +
        "damage equal to its power to that creature."

    spell {
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Matching(GameObjectFilter.Any.opponentControls()),
            onPrevented = Effects.If(
                Conditions.EntityMatches(EffectTarget.DamageSource, GameObjectFilter.Creature),
                Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Creature.commander().youControl()),
                    Effects.DealDamage(
                        DynamicAmounts.powerOf(EffectTarget.IterationEntity),
                        EffectTarget.DamageSource,
                        damageSource = EffectTarget.IterationEntity
                    )
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "455"
        artist = "Erion Makuo"
        flavorText = "\"Your powers even transcend Bahamut's... Alexander, I've been waiting for you.\"\n—Kuja"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2327bf49-348c-44e5-9a6b-97ef1c810079.jpg?1783904652"
    }
}
