package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpurnmageAdvocate = card("Spurnmage Advocate") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad"
    power = 1
    toughness = 1
    oracleText = "{T}: Return two target cards from an opponent's graveyard to their hand. Destroy target attacking " +
        "creature."

    activatedAbility {
        cost = Costs.Tap
        val (first, second) = targets(
            TargetFilter(GameObjectFilter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD),
            count = 2,
            sameOwner = true
        )
        val attacker = target(TargetFilter.AttackingCreature)
        effect = Effects.ReturnToHandFromGraveyard(first) then
            Effects.ReturnToHandFromGraveyard(second) then Effects.Destroy(attacker)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Ron Spears"
        flavorText = "\"Our unity humbles our foes.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/008c8d72-097e-472d-88c8-78bf29e42e32.jpg?1783945132"
        ruling("2004-10-04", "The ability is not countered if both cards are missing from the graveyard on resolution and the creature target is there. This makes it possible to have two Spurnmage Advocates both target the same two cards and end up destroying two creatures.")
        ruling("2004-10-04", "You can’t activate this ability unless a single opponent has at least two cards in their graveyard to target.")
    }
}
