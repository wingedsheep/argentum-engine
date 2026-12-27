package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BaboonSpirit = card("Baboon Spirit") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Monkey Spirit"
    power = 2
    toughness = 4
    oracleText = "Whenever another nontoken Spirit you control enters, create a 1/1 colorless Spirit creature token " +
        "with \"This token can't block or be blocked by non-Spirit creatures.\"\n" +
        "{3}{U}: Exile another target creature you control. Return it to the battlefield under its owner's " +
        "control at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.withSubtype("Spirit").youControl().nontoken()).enters()
        effect = Effects.CreateToken(
            1, 1, emptySet(), setOf("Spirit"), name = "Spirit",
            imageUri = "https://cards.scryfall.io/normal/front/f/5/f59eba51-458a-40e0-b754-999f91d5d839.jpg?1764117653",
            staticAbilities = listOf(
                CantBeBlockedExceptBy(blockerFilter = GameObjectFilter.Permanent.withSubtype("Spirit")),
                CanOnlyBlockCreaturesWith(blockerFilter = GameObjectFilter.Permanent.withSubtype("Spirit"))
            )
        )
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.Exile(t) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Move(t, Zone.BATTLEFIELD))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Daniel Romanovsky"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b5a7f24-63df-40fa-9200-c862544b0ffa.jpg?1783904830"
    }
}
