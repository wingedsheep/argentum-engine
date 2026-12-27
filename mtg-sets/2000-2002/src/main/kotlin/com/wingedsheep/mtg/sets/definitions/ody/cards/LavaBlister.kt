package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LavaBlister = card("Lava Blister") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target nonbasic land unless its controller has Lava Blister deal 6 damage to them."

    spell {
        val t = target(TargetFilter.NonbasicLand)
        val controller = EffectTarget.TargetController
        effect = Effects.May(
            Effects.DealDamage(6, controller),
            otherwise = Effects.Destroy(t),
            decisionMaker = controller,
            prompt = "Take 6 damage to save the land?"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "200"
        artist = "Rob Alexander"
        flavorText = "To treat flesh wounds, use earth. To treat earth wounds, use flesh.\n—Barbarian saying"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd0e9e53-2710-4c2a-a8e4-48f25375ebc7.jpg?1783945229"
    }
}
