package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SauronDinoDevotee = card("Sauron, Dino Devotee") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Dinosaur Vampire Villain"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever Sauron enters or attacks, choose one —\n" +
        "• Cure Cancer — You gain 3 life.\n" +
        "• Turn People into Dinosaurs — Put a saurian counter on another target creature. It's a green " +
        "Dinosaur with base power and toughness 5/5 for as long as it has a saurian counter on it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = ModalEffect.chooseOne(
            Mode.noTarget(Effects.GainLife(3), "Cure Cancer — You gain 3 life"),
            mode("Turn People into Dinosaurs — Put a saurian counter on another target creature") {
                val creature = target(TargetFilter.Creature.other())
                val duration = Duration.WhileAffectedHasCounter(CounterType.SAURIAN)
                effect = Effects.AddCounters(CounterType.SAURIAN, 1, creature) then
                    Effects.SetCreatureSubtypes(setOf("Dinosaur"), creature, duration) then
                    Effects.ChangeColor(creature, setOf(Color.GREEN), duration) then
                    Effects.SetBasePowerAndToughness(5, 5, creature, duration)
            }
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "731"
        artist = "Michal Ivan"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f8f9a5d-514b-491d-a802-3a7629340bca.jpg?1783903035"
    }
}
