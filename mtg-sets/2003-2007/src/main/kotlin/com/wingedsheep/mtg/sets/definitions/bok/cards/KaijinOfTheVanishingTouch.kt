package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KaijinOfTheVanishingTouch = card("Kaijin of the Vanishing Touch") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 0
    toughness = 3
    oracleText = "Defender (This creature can't attack.)\n" +
        "Whenever this creature blocks a creature, return that creature to its owner's hand at end of combat. (Return it only if it's on the battlefield.)"

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.blocks(attackerFilter = GameObjectFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.HAND, fromZone = Zone.BATTLEFIELD)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Randy Gallegos"
        flavorText = "When it's finished, all that's left of you is a ripple on a still pond."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39e177ce-98bf-4fbc-83d1-1f64ca5d86c6.jpg?1783944206"
    }
}
