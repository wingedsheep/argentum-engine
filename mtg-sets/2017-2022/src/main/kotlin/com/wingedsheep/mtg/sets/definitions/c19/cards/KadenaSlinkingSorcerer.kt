package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val KadenaSlinkingSorcerer = card("Kadena, Slinking Sorcerer") {
    manaCost = "{1}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Snake Wizard Sorcerer"
    power = 3
    toughness = 3
    oracleText = "The first face-down creature spell you cast each turn costs {3} less to cast.\n" +
        "Whenever a face-down creature you control enters, draw a card."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.FaceDownYouCast,
            modification = CostModification.ReduceGeneric(3),
            gating = CostGating.NthOfTypePerTurn(1),
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.faceDown().youControl()).enters()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "45"
        artist = "Caio Monteiro"
        flavorText = "\"The only constant in life is the unknown.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68a144f1-df18-4dc5-81c3-dff2af27527f.jpg?1783932799"
    }
}
