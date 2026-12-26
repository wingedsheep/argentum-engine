package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MindExtraction = card("Mind Extraction") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Target player reveals their hand and discards all cards of each of the sacrificed creature's colors."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            reveal(hand)
            val matching = filter(hand, GameObjectFilter.Any.sharingColorWith(EffectTarget.SacrificedAsCost()))
            discard(matching, player = t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d77ddcc-e66b-4036-8a55-ec42953918d1.jpg?1783945348"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
        ruling("2004-10-04", "If you sacrifice a colorless creature, you get to see their hand but they discard no cards.")
        ruling("2004-10-04", "If you sacrifice a multicolored creature, all cards that share at least one color with the creature are discarded.")
    }
}
