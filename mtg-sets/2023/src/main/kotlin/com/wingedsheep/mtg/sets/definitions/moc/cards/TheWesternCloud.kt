package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheWesternCloud = card("The Western Cloud") {
    colorIdentity = ""
    typeLine = "Plane — Gobakhan"
    oracleText = "Prevent all damage that would be dealt to creatures and planeswalkers you control.\nWhenever chaos ensues, create three tapped Treasure tokens. They each deal 1 damage to each creature and each planeswalker."

    val shielded = (GameObjectFilter.Creature or GameObjectFilter.Planeswalker).youControl()

    replacementEffect(
        PreventDamage(appliesTo = EventPattern.DamageEvent(
            source = GameObjectFilter.Any, recipient = Recipient.Object(shielded)
        ))
    )

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val recipients = GroupFilter(GameObjectFilter.Creature or GameObjectFilter.Planeswalker)
        effect = Effects.CreateTreasure(count = 3, tapped = true, imageUri = "https://cards.scryfall.io/normal/front/1/7/1728ad2d-c8a6-49e4-85bb-29934fa26208.jpg?1783916665") then
            Effects.ForEachInCollection(CollectionSlot(CREATED_TOKENS), Effects.Pipeline {
                val source = storeEntity(EffectTarget.IterationEntity)
                run(Effects.ForEachInGroup(recipients) {
                    Effects.DealDamage(1, it, damageSource = source.asTarget(0))
                })
            })
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Titus Lunter"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a0e558d-cfd7-4ecf-b951-50016e8cc569.jpg?1783917263"
        ruling("2023-04-14", "The Treasure tokens deal the damage, not The Western Cloud.")
    }
}
