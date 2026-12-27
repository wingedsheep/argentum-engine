package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val MycosynthGolem = card("Mycosynth Golem") {
    manaCost = "{11}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 4
    toughness = 5
    oracleText = "Affinity for artifacts (This spell costs {1} less to cast for each artifact you control.)\n" +
        "Artifact creature spells you cast have affinity for artifacts. (They cost {1} less to cast for " +
        "each artifact you control.)"

    keywordAbility(KeywordAbility.Affinity(CardType.ARTIFACT))

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.ArtifactCreature),
            modification = CostModification.ReduceGenericBy(CostReductionSource.ArtifactsYouControl)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3200fa2-182f-4515-b326-ab4fdb95c8c1.jpg?1783944377"
        ruling("2004-12-01", "The spells gain affinity for artifacts as they’re put onto the stack. They don’t have the ability while they’re cards in your hand.")
        ruling("2004-12-01", "If Mycosynth Golem is sacrificed as part of the cost to cast a spell, the cost reduction will already be locked in, and the cost won’t be increased.")
        ruling("2004-12-01", "Two or more instances of the affinity ability are cumulative, even if they’re both affinity for the same thing.")
    }
}
