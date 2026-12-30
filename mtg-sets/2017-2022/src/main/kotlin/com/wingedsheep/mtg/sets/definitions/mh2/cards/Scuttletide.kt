package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Scuttletide = card("Scuttletide") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{1}, Discard a card: Create a 0/3 blue Crab creature token.\n" +
        "Delirium — Crabs you control get +1/+1 as long as there are four or more card types among cards in your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Discard())
        effect = Effects.CreateToken(
            power = 0, toughness = 3, colors = setOf(Color.BLUE), creatureTypes = setOf("Crab"),
            imageUri = "https://cards.scryfall.io/normal/front/7/e/7ef7f37a-b7f5-45a1-8f2b-7097089ca2e5.jpg?1783926593"
        )
    }

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Permanent.withSubtype("Crab").youControl()))
        condition = Conditions.Delirium()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Yeong-Hao Han"
        flavorText = "\"We're going to need more butter.\"\n—Ghoulcaller Gisa"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38e4ce27-aba2-4a3f-8de7-d442323d8be2.jpg?1783926871"
        ruling("2021-06-18", "The token is named Clue Token and has the artifact subtype Clue. Clue isn't a creature type.")
        ruling("2021-06-18", "You can't sacrifice a Clue to activate its own ability and also to activate another ability that requires sacrificing a Clue (or any artifact) as a cost, such as that of Lonis, Cryptozoologist.")
        ruling("2021-06-18", "The tokens are normal artifacts. For example, one can be sacrificed to activate the ability of Breya's Apprentice and one can be the target of Break Ties.")
        ruling("2021-06-18", "The triggered ability triggers when creatures are declared as attackers attacking you or a planeswalker you control. It will not trigger if an effect puts a creature onto the battlefield attacking you or a planeswalker you control.")
        ruling("2021-06-18", "The card types that can appear in a graveyard are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Vedalken and Wizard are subtypes, not card types.")
        ruling("2021-06-18", "Discarding a card is part of the cost of Scuttletide's first ability. There is no time for players to respond to the ability before the discarded card is in the graveyard.")
    }
}
