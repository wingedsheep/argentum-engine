package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoltenInfluence = card("Molten Influence") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Counter target instant or sorcery spell unless its controller has Molten Influence deal 4 damage " +
        "to them."

    spell {
        val t = target(TargetFilter.InstantOrSorcerySpellOnStack)
        val controller = EffectTarget.TargetController
        effect = Effects.May(
            Effects.DealDamage(4, controller),
            otherwise = Effects.CounterSpell(),
            decisionMaker = controller,
            prompt = "Take 4 damage to stop Molten Influence from countering the spell?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "207"
        artist = "Franz Vohwinkel"
        flavorText = "Lavamancers make simple requests: obey or die."
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c2b326b-d177-4a03-a0a3-fe2c2d4af272.jpg?1783945227"
    }
}
