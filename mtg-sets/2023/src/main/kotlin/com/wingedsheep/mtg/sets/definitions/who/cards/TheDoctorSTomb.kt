package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChangeWith
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheDoctorSTomb = card("The Doctor's Tomb") {
    colorIdentity = ""
    typeLine = "Plane — Trenzalore"
    oracleText = "If a creature would die, instead exile it and that creature's controller loses 2 life.\nWhenever chaos ensues, redistribute any number of players' life totals. (Each of those players gets one life total back.)"

    replacementEffect(RedirectZoneChangeWith(
        newDestination = Zone.EXILE,
        additionalEffect = Effects.LoseLife(2, EffectTarget.ControllerOfTriggeringEntity),
        appliesTo = EventPattern.ZoneChangeEvent(
            filter = GameObjectFilter.Creature, from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD,
        ),
    ))

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.RedistributeLifeTotals()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "580"
        artist = "Anato Finnstark"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/2456bb33-6380-4b4d-bf23-7b071fc22be2.jpg?1783914470"
        ruling("2023-10-13", "You can't split up a life total when you redistribute it. For example, suppose that in a two-player game your life total is 5 and your opponent's life total is 15 when the chaos ability starts to resolve. You can choose to (a) leave the life totals as they are or (b) make your life total 15 and your opponent's 5. You can't choose to make your life total 20 and your opponent's 0.")
        ruling("2023-10-13", "You choose which player gets which life total when the chaos ability resolves.")
    }
}
