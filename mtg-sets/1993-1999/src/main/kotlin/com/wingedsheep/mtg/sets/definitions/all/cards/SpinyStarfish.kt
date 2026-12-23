package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val SpinyStarfish = card("Spiny Starfish") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Starfish"
    power = 0
    toughness = 1
    oracleText = "{U}: Regenerate this creature.\n" +
        "At the beginning of each end step, if this creature regenerated this turn, create a 0/1 blue " +
        "Starfish creature token for each time it regenerated this turn."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        val times = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.RegenerationsThisTurn)
        interveningIf = Conditions.CompareAmounts(times, ComparisonOperator.GT, 0)
        effect = Effects.CreateToken(
            count = times, power = 0, toughness = 1,
            colors = setOf(Color.BLUE), creatureTypes = setOf("Starfish"),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4242dda-6078-481d-a068-e7b10c873b89.jpg?1783947193"
        ruling("2009-10-01", "Spiny Starfish’s first ability creates a regeneration shield for it. Spiny Starfish’s second ability checks whether it _used_ any regeneration shields that turn, not whether any regeneration shields were created for it.")
        ruling("2009-10-01", "The second ability doesn’t care where the regeneration shields Spiny Starfish used that turn came from. If it regenerated due to a regeneration shield from Refresh, for example, the ability will still put a Starfish token onto the battlefield.")
        ruling("2009-10-01", "The second ability has an “intervening ‘if’ clause,” so it won’t trigger at all unless Spiny Starfish had regenerated that turn. However, the number of tokens that are created isn’t determined until the ability resolves (in case it regenerates again before that time).")
        ruling("2009-10-01", "If Spiny Starfish regenerates during the end step after its second ability has resolved, no tokens will be created as a result.")
    }
}
