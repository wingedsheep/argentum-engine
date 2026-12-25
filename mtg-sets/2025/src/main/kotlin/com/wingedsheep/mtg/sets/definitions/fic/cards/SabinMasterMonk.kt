package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

val SabinMasterMonk = card("Sabin, Master Monk") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Noble Monk"
    power = 4
    toughness = 3
    oracleText = "Double strike\n" +
        "Blitz—{2}{R}{R}, Discard a card. (If you cast this spell for its blitz cost, it gains haste and " +
        "\"When this creature dies, draw a card.\" Sacrifice it at the beginning of the next end step.)\n" +
        "You may cast this card from your graveyard using its blitz ability."

    keywords(Keyword.DOUBLE_STRIKE)

    keywordAbility(KeywordAbility.blitz("{2}{R}{R}", Costs.additional.DiscardCards()))

    staticAbility {
        ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD), castUsing = Keyword.BLITZ)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Kevin Glint"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43bacd07-fdaf-4ce4-bf7a-dda55a99d460.jpg?1783906355"
        ruling("2025-06-06", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it's still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2025-06-06", "If you choose to pay the blitz cost rather than the mana cost, you're still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
        ruling("2025-06-06", "You don't have to attack with the creature with blitz unless another ability says you do.")
        ruling("2025-06-06", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won't have haste, won't be sacrificed, and its controller won't draw a card when it dies.")
        ruling("2025-06-06", "The triggered ability that lets its controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
    }
}
