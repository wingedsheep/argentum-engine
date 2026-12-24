package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val ErisRoarOfTheStorm = card("Eris, Roar of the Storm") {
    manaCost = "{8}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Elemental Warlock"
    power = 4
    toughness = 4
    oracleText = "This spell costs {2} less to cast for each different mana value among instant and sorcery cards " +
        "in your graveyard.\n" +
        "Flying, prowess\n" +
        "Whenever you cast your second spell each turn, create a 4/4 red Dragon Elemental creature token " +
        "with flying and prowess."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.InstantOrSorcery)
                    .distinctValues(CardNumericProperty.MANA_VALUE) * 2))
        )
    }

    keywords(Keyword.FLYING, Keyword.PROWESS)

    triggeredAbility {
        trigger = Triggers.you.castsNth(2)
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Dragon", "Elemental"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.FLYING, Keyword.PROWESS),
            imageUri = "https://cards.scryfall.io/normal/front/a/5/a59cf525-c9b6-4dc1-9f98-199436fb90f4.jpg?1783911679"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Aurore Folny"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1adce281-4d5a-44d2-8cfa-25f860b015ff.jpg?1783911971"
        ruling("2024-04-12", "The mana value of a split card in the graveyard is the total mana value of both halves of that card. It does not have two mana values.")
        ruling("2024-04-12", "Spells that were cast before Eris entered the battlefield count. If Eris was the first spell you cast this turn, the next spell you cast this turn is your second spell.")
        ruling("2024-04-12", "The mana value of a double-faced card in your graveyard is always the mana value of the front face.")
        ruling("2024-04-12", "If the mana cost of a card in your graveyard includes {X}, X is 0 for the purpose of determining its mana value.")
    }
}
