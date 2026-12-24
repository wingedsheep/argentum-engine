package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JefferiesTube = card("Jefferies Tube") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Put two charge counters on target artifact.\n" +
        "{3}, {T}: Target creature you control can't be blocked this turn.\n" +
        "{4}, {T}: Draw a card. You may put a land card from your hand onto the battlefield tapped."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter.Artifact)
        effect = Effects.AddCounters(CounterType.CHARGE, 2, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.DrawCards(1) then Patterns.Hand.putFromHand(filter = GameObjectFilter.Land, entersTapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Edouard"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b81db51-ae7e-4f4b-9071-afabc72f61c0.jpg?1793281286"
        ruling("2026-10-07", "Once a creature has been blocked, activating the second ability of Jefferies Tube targeting that creature won't cause it to become unblocked.")
    }
}
