package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhostCouncilOfOrzhova = card("Ghost Council of Orzhova") {
    manaCost = "{W}{W}{B}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "When Ghost Council of Orzhova enters, target opponent loses 1 life and you gain 1 life.\n" +
        "{1}, Sacrifice a creature: Exile Ghost Council of Orzhova. Return it to the battlefield under its owner's control at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.LoseLife(1, opponent) then Effects.GainLife(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.If(
            Conditions.SourceInZone(Zone.BATTLEFIELD),
            Patterns.Exile.exileUntilEndStep(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d83a5785-a9a9-4a07-82c7-97dc5b9a2475.jpg"
        ruling("2006-02-01", "Sacrificing Ghost Council of Orzhova to its own ability means it will wind up in the graveyard, not exiled.")
        ruling("2006-02-01", "Normally, Ghost Council of Orzhova will return to the battlefield at the end of the same turn it's exiled. But if it's exiled during the End step, it's too late to return it this turn. It has to wait to return to the battlefield until the next End step.")
        ruling("2006-02-01", "When Ghost Council of Orzhova is exiled, any Auras or Equipment on it fall off and any counters on it are removed. When it returns to the battlefield, it comes back untapped and is treated as a new version of the card.")
    }
}
