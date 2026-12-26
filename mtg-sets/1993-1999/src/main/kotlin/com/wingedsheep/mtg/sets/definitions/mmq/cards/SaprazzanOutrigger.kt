package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaprazzanOutrigger = card("Saprazzan Outrigger") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk"
    power = 5
    toughness = 5
    oracleText = "When this creature attacks or blocks, put it on top of its owner's library at end of combat."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.PutOnTopOfLibrary(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Doug Chaffee"
        flavorText = "The Saprazzans excel at both tactics: hit *and* run."
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b28048f1-4cf5-4389-9e69-9b5e1bc95396.jpg?1783945961"
    }
}
