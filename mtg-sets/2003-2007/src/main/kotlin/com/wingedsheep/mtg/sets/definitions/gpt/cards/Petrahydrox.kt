package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Petrahydrox = card("Petrahydrox") {
    manaCost = "{3}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Weird"
    power = 3
    toughness = 3
    oracleText = "({U/R} can be paid with either {U} or {R}.)\n" +
        "When this creature becomes the target of a spell or ability, return this creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "148"
        artist = "Anthony S. Waters"
        flavorText = "It departs through the streets' fissures with a sound like gravel pouring into a pond."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b876fa0-4018-43a2-8911-e1525f95f09f.jpg"
        ruling("2024-01-12", "Petrahydrox's ability triggers only if it's on the battlefield when it becomes the target of a spell or ability.")
        ruling("2024-01-12", "Petrahydrox's ability resolves before the spell or ability that caused it to trigger. It resolves even if that spell or ability is countered.")
        ruling("2024-01-12", "If the spell or ability that targets Petrahydrox has no other targets, it won't resolve (because it no longer has a legal target after Petrahydrox has returned to its owner's hand).")
    }
}
