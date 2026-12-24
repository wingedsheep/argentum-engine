package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val SisterRepentia = card("Sister Repentia") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Warrior"
    power = 5
    toughness = 1
    oracleText = "Martyrdom — When this creature dies, you gain 2 life and draw two cards.\n" +
        "Miracle {W}{B} (You may cast this card for its miracle cost when you draw it if it's the first " +
        "card you drew this turn.)"

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.GainLife(2) then Effects.DrawCards(2)
    }

    keywordAbility(KeywordAbility.miracle("{W}{B}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Seseon Yoon"
        flavorText = "\"I shall seek the Emperor's forgiveness in the darkest places of the night.\"\n—Oath of the Penitent"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/743c5111-9e94-4f08-9c01-92411e8a2317.jpg?1783920832"
        ruling("2022-10-07", "If the card with miracle leaves your hand before the triggered ability resolves, you won't be able to cast it using its miracle ability.")
        ruling("2022-10-07", "You can cast a card for its miracle cost only as the miracle triggered ability resolves. If you don't want to cast it at that time (or you can't cast it, perhaps because there are no legal targets available), you won't be able to cast it later for the miracle cost.")
        ruling("2022-10-07", "You can reveal and cast a card with miracle on any turn, not just your own, if it's the first card you've drawn that turn.")
        ruling("2022-10-07", "It's important to reveal a card with miracle before it is mixed with the other cards in your hand.")
        ruling("2022-10-07", "Multiple card draws are always treated as a sequence of individual card draws. For example, if you haven't drawn any cards yet during a turn and cast a spell that instructs you to draw three cards, you'll draw them one at a time. Only the first card drawn this way may be revealed and cast using its miracle ability.")
        ruling("2022-10-07", "Miracle is an alternative cost to cast the spell with miracle. It can't be combined with other alternative costs, such as casting a spell \"without paying its mana cost.\"")
        ruling("2022-10-07", "You don't have to reveal a drawn card with miracle if you don't wish to cast it at that time.")
        ruling("2022-10-07", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a miracle cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2022-10-07", "You cast the card with miracle during the resolution of the triggered ability. Ignore any timing rules based on the card's type.")
        ruling("2022-10-07", "If an effect puts a card into your hand without using the word \"draw,\" the card wasn't drawn.")
        ruling("2022-10-07", "You still draw the card, whether you use the miracle ability or not. Any ability that triggers whenever you draw a card, for example, will trigger. If you don't cast the card using its miracle ability, it will remain in your hand.")
    }
}
