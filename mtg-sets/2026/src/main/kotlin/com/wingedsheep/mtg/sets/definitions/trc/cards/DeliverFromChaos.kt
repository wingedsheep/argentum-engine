package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeliverFromChaos = card("Deliver from Chaos") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Instant"
    oracleText = "Exile target artifact or creature. Create X 1/1 colorless Borg artifact creature tokens, where X " +
        "is that permanent's mana value."

    spell {
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact))
        effect = Effects.Pipeline {
            val manaValue = storeNumber(DynamicAmounts.manaValueOf(t))
            run(Effects.Exile(t))
            run(Effects.CreateToken(
                power = 1, toughness = 1, count = manaValue.amount,
                creatureTypes = setOf("Borg"),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/6/6/662d060a-719c-42bf-8bee-cf602a045ff0.jpg?1793364924"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Bastien L. Deharme"
        flavorText = "\"Brave words. I've heard them before, from thousands of species across thousands of worlds, since long before you were created.\"\n—The Borg Queen"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be626968-2f2d-4126-b686-f1567f1ca0dc.jpg?1793020997"
        ruling("2026-10-07", "Use the mana value of the exiled permanent as it last existed on the battlefield to determine the value of X.")
        ruling("2026-10-07", "If the target permanent is an illegal target as Deliver from Chaos tries to resolve, it won't resolve and none of its effects will happen. You won't create any Borg tokens.")
    }
}
