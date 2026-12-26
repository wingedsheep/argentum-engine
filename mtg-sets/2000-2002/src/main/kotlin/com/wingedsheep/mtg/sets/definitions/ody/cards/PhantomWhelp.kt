package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhantomWhelp = card("Phantom Whelp") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion Dog"
    power = 2
    toughness = 2
    oracleText = "When this creature attacks or blocks, return it to its owner's hand at end of combat. (Return it " +
        "only if it's on the battlefield.)"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.ReturnToHand(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Wayne England"
        flavorText = "It lurks in the mist, waiting for stragglers to fall behind. When the fog clears, nothing remains but footprints."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9216e73b-56ef-48b9-a6a1-b370fb0d97c1.jpg?1783945259"
    }
}
