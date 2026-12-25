package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Scapegoat = card("Scapegoat") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Return any number of target creatures you control to their owner's hand."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val chosen = targets(TargetFilter.CreatureYouControl, optional = true, unlimited = true)
        effect = Effects.ForEachTargetOf(chosen, Effects.ReturnToHand(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Daren Bader"
        flavorText = "\"Enjoy your deception, Vuel,\" Gerrard said as Volrath's features melted from the dead shapeshifter. \"I'll count this one as practice.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20454d36-d98d-4421-b3aa-d2dd4b368d84.jpg?1783946574"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
    }
}
