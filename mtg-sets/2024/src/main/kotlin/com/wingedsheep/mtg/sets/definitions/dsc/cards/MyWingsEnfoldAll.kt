package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyWingsEnfoldAll = card("My Wings Enfold All") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, choose one —\n• Draw two cards.\n• Until end of turn, whenever you cast an instant or sorcery spell, copy it. You may choose new targets for the copy."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Modal(
            modes = listOf(
                mode("Draw two cards") {
                    effect = Effects.DrawCards(2)
                },
                mode("Copy each instant or sorcery spell you cast this turn") {
                    effect = Effects.CreateDelayedTrigger(
                        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery),
                        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity),
                        fireOnce = false,
                        expiry = DelayedTriggerExpiry.EndOfTurn
                    )
                }
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "348"
        artist = "A. M. Sartor"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64c9bdfc-b6d7-4c97-8837-3d3e5b89a51b.jpg?1783909546"
        ruling("2024-09-20", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2024-09-20", "If the spell that's copied has an X whose value was determined as it was cast, the copy will have the same value of X.")
        ruling("2024-09-20", "The copy created by the second mode will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. The new targets must be legal.")
        ruling("2024-09-20", "You can't choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
    }
}
