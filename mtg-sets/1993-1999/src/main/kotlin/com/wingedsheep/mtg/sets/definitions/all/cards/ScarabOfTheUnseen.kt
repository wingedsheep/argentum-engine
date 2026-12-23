package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScarabOfTheUnseen = card("Scarab of the Unseen") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Return all Auras attached to target permanent you own to their " +
        "owners' hands. Draw a card at the beginning of the next turn's upkeep."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val permanent = target(TargetFilter(GameObjectFilter.Permanent.ownedByYou()))
        effect = Effects.Pipeline {
            toHand(gather(CardSource.AttachedTo(permanent, GameObjectFilter.Enchantment.withSubtype("Aura"))))
        } then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "128"
        artist = "Sandra Everingham"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5da1c71-6059-4e4e-933d-dbca1cc4bd15.jpg?1783947160"
    }
}
