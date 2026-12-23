package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RitualOfTheMachine = card("Ritual of the Machine") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Gain control of target nonartifact, nonblack creature."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val creature = target(TargetFilter.Creature.nonartifact().notColor(Color.BLACK))
        effect = Effects.GainControl(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Anson Maddocks"
        flavorText = "\"Rumors persist of dark deeds performed in the depths of Soldev. When will Dagsson heed the danger therein?\"\n—Sorine Relicbane, Soldevi Heretic"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/537b4109-ae7c-451a-8576-97f817a70d75.jpg?1783947183"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
    }
}
