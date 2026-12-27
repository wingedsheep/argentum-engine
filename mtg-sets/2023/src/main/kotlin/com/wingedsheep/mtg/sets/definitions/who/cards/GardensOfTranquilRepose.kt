package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val GardensOfTranquilRepose = card("Gardens of Tranquil Repose") {
    colorIdentity = ""
    typeLine = "Plane — Necros"
    oracleText = "Suspended Animation — Whenever a creature dies, exile it. Its controller scries 1.\nWhenever chaos ensues, create X 3/3 black Dalek artifact creature tokens with menace, where X is one plus the number of cards exiled with Gardens of Tranquil Repose."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        effect = Effects.ExileLinkedToSource(EffectTarget.TriggeringEntity) then
            Effects.Scry(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val count = DynamicAmount.Add(DynamicAmounts.fixed(1), DynamicAmounts.linkedExileCardCount())
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = count,
            colors = setOf(Color.BLACK), creatureTypes = setOf("Dalek"),
            keywords = setOf(Keyword.MENACE), artifactToken = true,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "583"
        artist = "Álvaro Calvo Escudero"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb753c00-303d-49f3-ad98-b7772cc4a274.jpg?1783914468"
    }
}
