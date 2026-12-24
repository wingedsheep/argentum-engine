package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BenefactorsDraught = card("Benefactor's Draught") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Untap all creatures. Until end of turn, whenever a creature an opponent controls blocks, draw a " +
        "card.\n" +
        "Draw a card."

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.Untap(EffectTarget.IterationEntity)) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).blocks(),
                effect = Effects.DrawCards(1),
            ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Scott Murphy"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e40f3dfb-3c5d-468a-9e0e-610ad3e11787.jpg?1783937087"
        ruling("2016-11-08", "You must cast Benefactor’s Draught before blockers are declared in order to draw any cards from its delayed triggered ability.")
        ruling("2016-11-08", "If multiple copies of Benefactor’s Draught resolve in one turn, each creates a delayed triggered ability and each will trigger when its condition is met.")
        ruling("2016-11-08", "Each player will have a chance to cast instants and activate abilities after Benefactor’s Draught’s delayed triggered abilities have resolved, before combat damage is dealt.")
    }
}
