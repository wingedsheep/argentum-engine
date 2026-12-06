package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Tectonic Edge
 * Land
 * {T}: Add {C}.
 * {1}, {T}, Sacrifice this land: Destroy target nonbasic land. Activate only if an opponent
 * controls four or more lands.
 *
 * "An opponent controls four or more lands" is existential per opponent — the greatest land
 * count among your opponents is at least four (the Razorlash Transmogrant shape) — so two
 * opponents with two lands each in multiplayer do not satisfy it. The restriction is checked
 * only on activation; the target may be any nonbasic land, including your own.
 */
val TectonicEdge = card("Tectonic Edge") {
    manaCost = ""
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}, {T}, Sacrifice this land: Destroy target nonbasic land. Activate only if an " +
        "opponent controls four or more lands."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        val land = target(TargetFilter.NonbasicLand)
        effect = Effects.Destroy(land)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.CompareAmounts(
                    DynamicAmounts.greatestAmongPlayers(
                        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(),
                        players = Player.EachOpponent
                    ),
                    ComparisonOperator.GTE,
                    4
                )
            )
        )
        description = "{1}, {T}, Sacrifice this land: Destroy target nonbasic land. Activate only " +
            "if an opponent controls four or more lands."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Vincent Proce"
        flavorText = "\"We move because the earth does.\"\n—Bruse Tarl, Goma Fada nomad"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fdcf5c0f-9d18-406d-a930-c179a781264f.jpg?1783942034"
        ruling(
            "2010-03-01",
            "Tectonic Edge's second ability checks how many lands an opponent controls only at " +
                "the time you activate the ability."
        )
        ruling(
            "2010-03-01",
            "Assuming you can activate Tectonic Edge's second ability, you can target any " +
                "nonbasic land with it (not just one controlled by an opponent that controls four " +
                "or more lands)."
        )
    }
}
