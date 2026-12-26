package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CeremonialGuard = card("Ceremonial Guard") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 4
    oracleText = "When this creature attacks or blocks, destroy it at end of combat."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.Destroy(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "182"
        artist = "Daren Bader"
        flavorText = "\"These guards are the most disciplined military unit in the city. They couldn't fight their way out of a broom closet, but they've got discipline.\"\n—Gerrard, to Sisay"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a6c69d1-5295-419f-bb8f-af826bf92cb3.jpg?1783945941"
    }
}
