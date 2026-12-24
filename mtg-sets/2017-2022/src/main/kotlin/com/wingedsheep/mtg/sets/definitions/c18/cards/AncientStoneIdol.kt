package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val AncientStoneIdol = card("Ancient Stone Idol") {
    manaCost = "{10}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 12
    toughness = 12
    oracleText = "Flash\n" +
        "This spell costs {1} less to cast for each attacking creature.\n" +
        "Trample\n" +
        "When this creature dies, create a 6/12 colorless Construct artifact creature token with trample."

    keywords(Keyword.FLASH, Keyword.TRAMPLE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.PermanentsOnBattlefieldMatching(filter = GameObjectFilter.Creature.attacking()),
            ),
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 6, toughness = 12,
            creatureTypes = setOf("Construct"),
            artifactToken = true,
            keywords = setOf(Keyword.TRAMPLE),
            imageUri = "https://cards.scryfall.io/normal/front/8/9/8936efa7-c4d0-426d-977b-38c957a9f025.jpg?1783934350",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Josh Hass"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3975f5c-5dcd-40b8-9311-01a173c40381.jpg?1783934324"
        ruling("2018-07-13", "If there are enough attacking creatures, Ancient Stone Idol's cost can be reduced to {0}.")
        ruling("2018-07-13", "The total cost to cast a spell is locked in before you pay that cost. For example, if you control five attacking creatures, including one you can sacrifice to add {C}, Ancient Stone Idol costs {5} to cast. Then you can sacrifice the creature when you activate mana abilities just before paying the cost, and it still costs only {5} to cast.")
        ruling("2018-07-13", "Ancient Stone Idol's cost is reduced for each attacking creature, not just creatures attacking you. It even counts your attacking creatures.")
    }
}
