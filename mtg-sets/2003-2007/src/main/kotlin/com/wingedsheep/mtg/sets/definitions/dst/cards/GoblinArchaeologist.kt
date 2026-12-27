package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinArchaeologist = card("Goblin Archaeologist") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Artificer"
    power = 1
    toughness = 2
    oracleText = "{R}, {T}: Flip a coin. If you win the flip, destroy target artifact and untap this creature. If " +
        "you lose the flip, sacrifice this creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val t = target(TargetFilter.Artifact)
        effect = Effects.FlipCoin(
            wonEffect = Effects.Destroy(t) then Effects.Untap(EffectTarget.Self),
            lostEffect = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Jim Nelson"
        flavorText = "Always easily impressed, Durg was about to be blown away."
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a326a7d0-8e24-4ae4-9014-ca6eb6983644.jpg?1783944438"
    }
}
