package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LocustSwarm = card("Locust Swarm") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{G}: Regenerate this creature.\n" +
        "{G}: Untap this creature. Activate only once each turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.Untap(EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "226"
        artist = "William Donohoe"
        flavorText = "Better a fierce thunderhead than a sky filled with locusts."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd269842-4c31-4398-9451-be0d941397ac.jpg?1783947063"
    }
}
