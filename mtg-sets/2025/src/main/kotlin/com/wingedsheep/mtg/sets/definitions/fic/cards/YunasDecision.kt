package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val YunasDecision = card("Yuna's Decision") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Continue the Pilgrimage — Sacrifice a creature. If you do, draw a card, then you may put a " +
        "creature card and/or a land card from your hand onto the battlefield.\n" +
        "• Find Another Way — Return one or two target permanent cards from your graveyard to your hand."

    spell {
        modal(chooseCount = 1) {
            mode("Continue the Pilgrimage") {
                effect = Effects.IfYouDo(
                    Effects.SacrificeOwn(GameObjectFilter.Creature),
                    Effects.DrawCards(1) then Effects.Pipeline {
                        val hand = gather(Zone.HAND)
                        val creature = chooseUpTo(1, hand, filter = GameObjectFilter.Creature, prompt = "Choose a creature")
                        val land = chooseUpTo(1, exclude(hand, creature), filter = GameObjectFilter.Land, prompt = "Choose a land")
                        move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                        move(land, CardDestination.ToZone(Zone.BATTLEFIELD))
                    },
                    successCriterion = SuccessCriterion.PermanentsSacrificed
                )
            }
            mode("Find Another Way") {
                target = TargetObject(filter = TargetFilter.PermanentInYourGraveyard, count = 2, minCount = 1)
                effect = Effects.ForEachTarget(Effects.ReturnToHandFromGraveyard(EffectTarget.ContextTarget(0)))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Yuu Fujiki"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/5044eedb-f7d9-4b65-aa5b-fb494d00facd.jpg?1783906349"
        ruling("2025-06-06", "Putting a land card onto the battlefield with the first mode of Yuna's Decision doesn't count as playing a land. You can put a land card onto the battlefield this way even if you've already played a land for the turn.")
    }
}
