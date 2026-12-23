package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EntreatTheDead = card("Entreat the Dead") {
    manaCost = "{X}{X}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return X target creature cards from your graveyard to the battlefield.\n" +
        "Miracle {X}{B}{B} (You may cast this card for its miracle cost when you draw it if it's the first " +
        "card you drew this turn.)"

    keywordAbility(KeywordAbility.miracle("{X}{B}{B}"))

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline {
            move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Deruchenko Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31a147bb-37ef-4a52-82e2-160a53323516.jpg?1783934339"
        ruling("2018-07-13", "If the card with miracle leaves your hand before the triggered ability resolves, you won't be able to cast it using its miracle ability.")
        ruling("2018-07-13", "You cast the card with miracle during the resolution of the triggered ability. Ignore any timing rules based on the card's type.")
        ruling("2018-07-13", "You can cast a card for its miracle cost only as the miracle triggered ability resolves. If you don't want to cast it at that time (or you can't cast it, perhaps because there are no legal targets available), you won't be able to cast it later for the miracle cost.")
        ruling("2018-07-13", "You don't have to reveal a drawn card with miracle if you don't wish to cast it at that time.")
        ruling("2018-07-13", "You still draw the card, whether you use the miracle ability or not. Any ability that triggers whenever you draw a card, for example, will trigger. If you don't cast the card using its miracle ability, it will remain in your hand.")
        ruling("2018-07-13", "If an effect puts a card into your hand without using the word \"draw,\" the card wasn't drawn.")
        ruling("2018-07-13", "Multiple card draws are always treated as a sequence of individual card draws. For example, if you haven't drawn any cards yet during a turn and cast a spell that instructs you to draw three cards, you'll draw them one at a time. Only the first card drawn this way may be revealed and cast using its miracle ability.")
        ruling("2018-07-13", "It's important to reveal a card with miracle before it is mixed with the other cards in your hand.")
        ruling("2018-07-13", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a miracle cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2018-07-13", "You can reveal and cast a card with miracle on any turn, not just your own, if it's the first card you've drawn that turn.")
        ruling("2018-07-13", "Miracle is an alternative cost to cast the spell with miracle. It can't be combined with other alternative costs, such as casting a spell \"without paying its mana cost.\"")
    }
}
