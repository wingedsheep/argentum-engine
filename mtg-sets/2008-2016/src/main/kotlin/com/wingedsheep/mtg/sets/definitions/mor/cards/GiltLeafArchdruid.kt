package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gilt-Leaf Archdruid — Morningtide #124
 * {3}{G}{G} · Creature — Elf Druid · 3/3
 *
 * Whenever you cast a Druid spell, you may draw a card.
 * Tap seven untapped Druids you control: Gain control of all lands target player controls.
 *
 * The tap cost has no {T} symbol, so summoning-sick Druids (the Archdruid included) can pay it.
 * The control change has no duration — it lasts indefinitely.
 */
val GiltLeafArchdruid = card("Gilt-Leaf Archdruid") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a Druid spell, you may draw a card.\n" +
        "Tap seven untapped Druids you control: Gain control of all lands target player controls."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype(Subtype.DRUID))
        effect = Effects.May(Effects.DrawCards(1))
    }

    activatedAbility {
        cost = Costs.TapPermanents(7, GameObjectFilter.Creature.withSubtype(Subtype.DRUID))
        val player = target(Targets.Player)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Land.targetPlayerControls(player)),
            Effects.GainControl(EffectTarget.IterationEntity, Duration.Permanent)
        )
        description = "Gain control of all lands target player controls."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a913f9b3-abbd-424b-8dea-061e15364fb0.jpg?1783942779"
        ruling(
            "2008-04-01",
            "Since the activated ability doesn't have a tap symbol in its cost, you can tap creatures " +
                "(including Gilt-Leaf Archdruid itself) that haven't been under your control since your " +
                "most recent turn began to pay the cost."
        )
        ruling(
            "2008-04-01",
            "The second ability's effect has no duration. You retain control of those lands until the " +
                "game ends or until some other effect causes them to change control."
        )
    }
}
