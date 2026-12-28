package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SwingingShip = card("Swinging Ship") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — After the first combat phase this turn, there's an additional combat phase. At the beginning of that combat, untap all creatures that attacked this turn."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.AddCombatPhaseAfter(
            ExtraPhaseAnchor.FirstCombat,
            atBeginningOfThatCombat = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.attackedThisTurn()),
                Effects.Untap(EffectTarget.IterationEntity)
            )
        )
    }

    metadata {
        attractionFaces = mapOf(
            "231a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/b/0/b0782b5d-57a9-4595-8f35-18d1881263f8.jpg?1783920474"),
            "231b" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/3/8/38a7dfaa-f2dc-4975-a4c2-25537a4874fc.jpg?1783920473"),
        )
        rarity = Rarity.RARE
        collectorNumber = "231a"
        artist = "Mike Burns"
        flavorText = "\"I feel just like Kari Zev! Ragavan, set a course for Lathnu!\"\n—Vorthos, Steward of Myth"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0782b5d-57a9-4595-8f35-18d1881263f8.jpg?1783920474"
        ruling("2022-10-07", "If you somehow visit Swinging Ship after the first combat phase of a turn has ended, it won’t have any effect. No additional combat phase will be created.")
        ruling("2022-10-07", "If you visit Swinging Ship multiple times before the first combat phase of a turn has ended, that many additional combat phases will happen, one at a time. At the beginning of each of those combats, any creature that attacked during any combat that turn will untap.")
        ruling("2022-10-07", "Swinging Ship won’t untap any creatures that entered the battlefield attacking. Those creatures never attacked, meaning they were never declared as attacking creatures.")
        ruling("2022-10-07", "If you somehow visit Swinging Ship during an opponent’s turn before their first combat phase ends, they will get an additional combat phase. Their creatures that attacked will untap.")
    }
}
