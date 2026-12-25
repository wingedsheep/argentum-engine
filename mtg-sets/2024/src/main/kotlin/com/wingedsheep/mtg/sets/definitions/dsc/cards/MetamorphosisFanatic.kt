package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MetamorphosisFanatic = card("Metamorphosis Fanatic") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Cleric"
    power = 4
    toughness = 4
    oracleText = "Lifelink\n" +
        "When this creature enters, return up to one target creature card from your graveyard to the " +
        "battlefield with a lifelink counter on it.\n" +
        "Miracle {1}{B} (You may cast this card for its miracle cost when you draw it if it's the first " +
        "card you drew this turn.)"

    keywords(Keyword.LIFELINK)

    keywordAbility(KeywordAbility.miracle("{1}{B}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureInYourGraveyard, optional = true)
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.LIFELINK)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Andreas Zafiratos"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16448d95-ee21-4def-b880-26f6f159c213.jpg?1783909658"
        ruling("2024-09-20", "You can reveal and cast a card with miracle on any turn, not just your own, if it's the first card you've drawn that turn.")
        ruling("2024-09-20", "Multiple card draws are always treated as a sequence of individual card draws. For example, if you haven't drawn any cards yet during a turn and cast a spell that instructs you to draw three cards, you'll draw them one at a time. Only the first card drawn this way may be revealed and cast using its miracle ability.")
        ruling("2024-09-20", "You can cast a card for its miracle cost only as the miracle triggered ability resolves. If you don't want to cast it at that time (or you can't cast it, perhaps because there are no legal targets available), you won't be able to cast it later for the miracle cost.")
        ruling("2024-09-20", "Miracle is an alternative cost to cast the spell with miracle. It can't be combined with other alternative costs, such as casting a spell \"without paying its mana cost.\" You may, however, pay additional costs, such as kicker. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2024-09-20", "If the card with miracle leaves your hand before the triggered ability resolves, you won't be able to cast it using its miracle ability.")
        ruling("2024-09-20", "It's important to reveal a card with miracle before it is mixed with the other cards in your hand.")
        ruling("2024-09-20", "You don't have to reveal a drawn card with miracle if you don't wish to cast it at that time.")
        ruling("2024-09-20", "You cast the card with miracle during the resolution of the triggered ability. Ignore any timing rules based on the card's type.")
        ruling("2024-09-20", "If an effect puts a card into your hand without using the word \"draw,\" the card wasn't drawn.")
        ruling("2024-09-20", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a miracle cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-09-20", "You still draw the card, whether you use the miracle ability or not. Any ability that triggers whenever you draw a card, for example, will trigger. If you don't cast the card using its miracle ability, it will remain in your hand.")
    }
}
