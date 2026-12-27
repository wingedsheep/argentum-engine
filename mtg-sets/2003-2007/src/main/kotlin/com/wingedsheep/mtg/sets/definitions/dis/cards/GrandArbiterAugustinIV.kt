package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val GrandArbiterAugustinIV = card("Grand Arbiter Augustin IV") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Advisor"
    power = 2
    toughness = 3
    oracleText = "White spells you cast cost {1} less to cast.\n" +
        "Blue spells you cast cost {1} less to cast.\n" +
        "Spells your opponents cast cost {1} more to cast."

    // Two separate statics, so a white-and-blue spell gets both reductions.
    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withColor(Color.WHITE)),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withColor(Color.BLUE)),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.OpponentsCast(GameObjectFilter.Any),
            modification = CostModification.IncreaseGeneric(1)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "The Arbiter is a conduit of justice, a will so disciplined that it dispenses justice " +
            "without ego or remorse."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2ac328b-923f-48dd-a4f5-de389ade9125.jpg?1783943401"
        ruling("2006-05-01", "Spells you cast that are both blue and white cost {2} less to cast.")
        ruling(
            "2006-05-01",
            "This reduces only generic mana portion of mana costs. A spell you cast with mana cost {1}{W}{U} " +
                "will cost {W}{U} to cast."
        )
    }
}
