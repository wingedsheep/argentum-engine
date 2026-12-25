package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveEscape
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheMasterOfKeys = card("The Master of Keys") {
    manaCost = "{X}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Enchantment Creature — Horror"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When The Master of Keys enters, put X +1/+1 counters on it and mill twice X cards.\n" +
        "Each enchantment card in your graveyard has escape. The escape cost is equal to the card's mana " +
        "cost plus exile three other cards from your graveyard. (You may cast cards from your graveyard " +
        "for their escape cost.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.castX(), EffectTarget.Self) then
            Patterns.Library.mill(DynamicAmounts.castX() * 2)
    }

    staticAbility {
        ability = GraveyardCardsHaveEscape(
            filter = GameObjectFilter.Enchantment,
            additionalCost = Costs.additional.ExileOtherCards(3)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Wisnu Tan"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3545341b-dacc-4ac8-976e-39754a62bbc3.jpg?1783909663"
        ruling("2024-09-20", "If a card with escape is put into your graveyard during your turn, you'll be able to cast it right away if it's legal to do so, before an opponent can take any actions.")
        ruling("2024-09-20", "If a card has no mana cost, its escape cost is an unpayable cost, so you can't cast it for that cost.")
        ruling("2024-09-20", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2024-09-20", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2024-09-20", "If a spell you're casting with escape has an additional cost of discarding cards or sacrificing permanents, you may exile cards discarded or sacrificed this way to pay that part of its escape cost.")
        ruling("2024-09-20", "If The Master of Keys is no longer on the battlefield when its second ability resolves, you'll still mill twice X cards.")
        ruling("2024-09-20", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
        ruling("2024-09-20", "After an escaped spell resolves, it returns to its owner's graveyard if it's not a permanent spell. If it is a permanent spell, it enters and will return to its owner's graveyard if it dies later. It can escape again.")
        ruling("2024-09-20", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2024-09-20", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
        ruling("2024-09-20", "If you're casting a Room with escape, you choose which half to cast, then pay the appropriate cost plus exiling three cards. The same is true for split cards, adventurer cards, and prototype cards.")
    }
}
