package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TouchOfVitae = card("Touch of Vitae") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature gains haste and \"{0}: Untap this creature. Activate only once.\"\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.HASTE, creature) then Effects.GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Free
                effect = Effects.Untap(EffectTarget.Self)
                restrictions = listOf(ActivationRestriction.Once)
                description = "{0}: Untap this creature. Activate only once."
            },
            target = creature
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "271"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48d2cd18-a24d-40e0-a654-777d9e623ae2.jpg?1783947470"
    }
}
