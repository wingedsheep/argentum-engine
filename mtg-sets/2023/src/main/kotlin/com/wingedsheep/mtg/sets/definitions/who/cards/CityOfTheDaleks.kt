package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CityOfTheDaleks = card("City of the Daleks") {
    colorIdentity = ""
    typeLine = "Plane — Skaro"
    oracleText = "Whenever you attack, target opponent loses X life, where X is the number of artifacts you control.\nWhenever chaos ensues, for each opponent, you create a 3/3 black Dalek artifact creature token with menace that attacks that opponent this turn if able. Those tokens gain haste. Sacrifice them at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        val opponent = target(Targets.Opponent)
        effect = Effects.LoseLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(), opponent)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.Pipeline {
            forEachPlayer(Player.EachOpponent) {
                run(Effects.CreateToken(
                    power = 3, toughness = 3, count = 1, sacrificeAtStep = Step.END,
                    controller = EffectTarget.PlayerRef(Player.ControllerOfSource),
                    colors = setOf(Color.BLACK), creatureTypes = setOf("Dalek"),
                    keywords = setOf(Keyword.MENACE), artifactToken = true,
                ))
                run(Effects.ForEachInCollection(
                    CollectionSlot.CreatedTokens,
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent) then
                        Effects.MarkMustAttackThisTurn(EffectTarget.IterationEntity, EffectTarget.Controller),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "575"
        artist = "Pavel Kolomeyets"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f82f5b7-b4b9-489a-bbd7-98faaa566515.jpg?1783914470"
    }
}
