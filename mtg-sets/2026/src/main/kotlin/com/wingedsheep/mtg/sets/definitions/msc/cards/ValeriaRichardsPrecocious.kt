package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val ValeriaRichardsPrecocious = card("Valeria Richards, Precocious") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Scientist Hero"
    power = 3
    toughness = 3
    oracleText = "Noncreature spells you cast cost {1} less to cast.\n" +
        "Whenever you cast your first noncreature spell each turn, draw a card."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Noncreature),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Noncreature)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Justyna Dura"
        flavorText = "\"Daddy went and built a very bad machine and forgot to tell anyone. Guess who just found it?\""
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e0c357b-c5e8-4082-b1ec-85d40d10524c.jpg?1783903287"
    }
}
