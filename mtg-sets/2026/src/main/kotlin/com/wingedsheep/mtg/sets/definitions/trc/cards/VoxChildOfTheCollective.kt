package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val VoxChildOfTheCollective = card("Võx, Child of the Collective") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Borg"
    power = 3
    toughness = 3
    oracleText = "When Võx enters and at the beginning of your first main phase, the next artifact creature spell " +
        "and the next Spacecraft spell you cast this turn have undaunted. (They cost {1} less to cast for " +
        "each opponent.)"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.beginningOf(Step.PRECOMBAT_MAIN))
        effect = Effects.ReduceNextSpellCost(DynamicAmounts.playerCount(), GameObjectFilter.ArtifactCreature) then
            Effects.ReduceNextSpellCost(DynamicAmounts.playerCount(), GameObjectFilter.Any.withSubtype("Spacecraft"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Carissa Susilo"
        flavorText = "\"We are the future.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46f7a693-8b99-49e9-866e-01ddb5b54f3e.jpg?1793020941"
        ruling("2026-10-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
    }
}
