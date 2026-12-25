package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StarkeOfRath = card("Starke of Rath") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "{T}: Destroy target artifact or creature. That permanent's controller gains control of Starke. " +
        "(This effect lasts indefinitely.)"

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.CreatureOrArtifact)
        effect = Effects.Pipeline {
            val controller = captureControllers(storeEntity(t))
            run(Effects.Destroy(t))
            run(Effects.GiveControl(EffectTarget.Self, controller.asTarget))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "205"
        artist = "Dan Frazier"
        flavorText = "\"I know to whom I owe the most loyalty, and I see him in the mirror every day.\"\n—Starke"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de398b32-10a3-45aa-9886-76806e1602c6.jpg?1783946623"
    }
}
