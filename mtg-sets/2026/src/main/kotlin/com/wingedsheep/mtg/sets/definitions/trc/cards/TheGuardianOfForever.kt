package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheGuardianOfForever = card("The Guardian of Forever") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Construct"
    power = 0
    toughness = 6
    oracleText = "Defender\n" +
        "{4}, Sacrifice another nontoken creature: Return that card to the battlefield under its owner's " +
        "control at the beginning of the next end step."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.SacrificeAnother(GameObjectFilter.Creature.nontoken()))
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Move(EffectTarget.SacrificedAsCost(), Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Uzuri"
        flavorText = "\"A question. Since before your sun burned hot in space and before your race was born, I have awaited a question.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b682a918-4f3a-41ce-90d9-f7acca9acfde.jpg?1793281284"
    }
}
