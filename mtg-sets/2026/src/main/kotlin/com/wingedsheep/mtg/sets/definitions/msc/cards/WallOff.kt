package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player

val WallOff = card("Wall Off") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "This spell costs {1} less to cast for each creature your opponents control.\n" +
        "Create a 0/4 colorless Wall creature token with defender. You gain 4 life."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Creature).count()))
        )
    }

    spell {
        effect = Effects.CreateToken(
            power = 0, toughness = 4, count = 1,
            creatureTypes = setOf("Wall"),
            keywords = setOf(Keyword.DEFENDER),
            imageUri = "https://cards.scryfall.io/normal/front/8/2/82d35a61-3c87-405d-b857-cf43067cb1c4.jpg?1783902804"
        ) then Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "614"
        artist = "Simon Dominic"
        flavorText = "\"It's the first ship back to Skrullos, gentlemen. There will be no invasion today.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/5/858182cb-060c-429f-86e9-3d88d2a3b205.jpg?1783903077"
    }
}
