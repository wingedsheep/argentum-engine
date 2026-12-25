package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMiracleToCardsInHand

val AminatouVeilPiercer = card("Aminatou, Veil Piercer") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 4
    oracleText = "At the beginning of your upkeep, surveil 2. (Look at the top two cards of your library, then put " +
        "any number of them into your graveyard and the rest on top of your library in any order.)\n" +
        "Each enchantment card in your hand has miracle. Its miracle cost is equal to its mana cost " +
        "reduced by {4}. (You may cast a card for its miracle cost when you draw it if it's the first card " +
        "you drew this turn.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Library.surveil(2)
    }

    staticAbility {
        ability = GrantMiracleToCardsInHand(filter = GameObjectFilter.Enchantment, genericReduction = 4)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f868023-6035-403d-ba91-7a4840c6c392.jpg?1783909663"
        ruling("2024-09-20", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a miracle cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-09-20", "Miracle is an alternative cost to cast the spell with miracle. It can't be combined with other alternative costs, such as casting a spell \"without paying its mana cost.\" You may, however, pay additional costs, such as kicker. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2024-09-20", "You cast the card with miracle during the resolution of the triggered ability. Ignore any timing rules based on the card's type.")
        ruling("2024-09-20", "You don't have to reveal a drawn card with miracle if you don't wish to cast it at that time.")
        ruling("2024-09-20", "It's important to reveal a card with miracle before it is mixed with the other cards in your hand.")
        ruling("2024-09-20", "You can reveal and cast a card with miracle on any turn, not just your own, if it's the first card you've drawn that turn.")
        ruling("2024-09-20", "If the card with miracle leaves your hand before the triggered ability resolves, you won't be able to cast it using its miracle ability.")
        ruling("2024-09-20", "You can cast a card for its miracle cost only as the miracle triggered ability resolves. If you don't want to cast it at that time (or you can't cast it, perhaps because there are no legal targets available), you won't be able to cast it later for the miracle cost.")
        ruling("2024-09-20", "If an effect puts a card into your hand without using the word \"draw,\" the card wasn't drawn.")
        ruling("2024-09-20", "Multiple card draws are always treated as a sequence of individual card draws. For example, if you haven't drawn any cards yet during a turn and cast a spell that instructs you to draw three cards, you'll draw them one at a time. Only the first card drawn this way may be revealed and cast using its miracle ability.")
        ruling("2024-09-20", "You still draw the card, whether you use the miracle ability or not. Any ability that triggers whenever you draw a card, for example, will trigger. If you don't cast the card using its miracle ability, it will remain in your hand.")
    }
}
