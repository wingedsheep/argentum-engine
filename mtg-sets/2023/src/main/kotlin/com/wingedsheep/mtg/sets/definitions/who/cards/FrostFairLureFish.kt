package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FrostFairLureFish = card("Frost Fair Lure Fish") {
    manaCost = "{5}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Fish"
    power = 7
    toughness = 7
    oracleText = "When this creature enters, create two 1/1 blue Fish creature tokens and create two tapped " +
        "Treasure tokens.\n" +
        "Fish you control have haste and can't be blocked by Humans.\n" +
        "Foretell {3}{U}{R}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Fish"),
            colors = setOf(Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/7/7/779b2dbe-70d9-4690-b05e-e828197f3afa.jpg?1783914705"
        ) then Effects.CreateTreasure(2, tapped = true)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Fish")))
    }

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.withSubtype("Human"), GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Fish")))
    }

    keywordAbility(KeywordAbility.foretell("{3}{U}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d85d8c7-07b2-4577-8c62-7a34dca73ad8.jpg?1783914634"
        ruling("2023-10-13", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant (like Frost Fair Lure Fish), you'll have to wait until your next turn to cast it.")
        ruling("2023-10-13", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
    }
}
