package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val FirecatBlitz = card("Firecat Blitz") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Create X 1/1 red Elemental Cat creature tokens with haste. Exile them at the beginning of the next end step.\n" +
        "Flashback—{R}{R}, Sacrifice X Mountains. (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.xValue(),
            power = 1, toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Elemental", "Cat"),
            keywords = setOf(Keyword.HASTE),
        ) then Effects.CreateDelayedTrigger(
            step = Step.END,
            carry = listOf(CollectionSlot.CreatedTokens),
            effect = Effects.Pipeline { exile(CollectionSlot.CreatedTokens) },
        )
    }

    keywordAbility(KeywordAbility.flashback("{R}{R}", Costs.additional.SacrificeX(Filters.MountainCard)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4e1d485-02d5-4a07-bcc6-d2a8d95763e8.jpg"
    }
}
