package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val TriumphOfSaintKatherine = card("Triumph of Saint Katherine") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Warrior"
    power = 5
    toughness = 5
    oracleText = "Lifelink\n" +
        "Praesidium Protectiva — When this creature is put into your graveyard from the battlefield, exile " +
        "it and the top six cards of your library in a face-down pile. If you do, shuffle that pile and " +
        "put it back on top of your library.\n" +
        "Miracle {1}{W} (You may cast this card for its miracle cost when you draw it if it's the first " +
        "card you drew this turn.)"

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.dies()
        triggerRestriction = Conditions.PlayerIs(Player.OwnerOfSource, Player.You)
        effect = Effects.Pipeline {
            val creature = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Any.sourceItself()))
            val cards = gather(CardSource.TopOfLibrary(6))
            ifNotEmpty(creature) {
                ifNotEmpty(cards, minSize = 6) {
                    exile(creature, faceDown = FaceDownMode.HIDDEN, asPile = true)
                    exile(cards, faceDown = FaceDownMode.HIDDEN, asPile = true)
                    val pile = shufflePile(listOf(creature, cards))
                    toLibraryTop(pile, order = CardOrder.Preserve)
                }
            }
        }
    }

    keywordAbility(KeywordAbility.miracle("{1}{W}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17★"
        artist = "David Astruga"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5eb88b0e-2582-4393-958e-490c07bde8ac.jpg?1786080682"
        ruling("2022-10-07", "Multiple card draws are always treated as a sequence of individual card draws. For example, if you haven't drawn any cards yet during a turn and cast a spell that instructs you to draw three cards, you'll draw them one at a time. Only the first card drawn this way may be revealed and cast using its miracle ability.")
        ruling("2022-10-07", "If an effect puts a card into your hand without using the word \"draw,\" the card wasn't drawn.")
        ruling("2022-10-07", "You don't have to reveal a drawn card with miracle if you don't wish to cast it at that time.")
        ruling("2022-10-07", "You cast the card with miracle during the resolution of the triggered ability. Ignore any timing rules based on the card's type.")
        ruling("2022-10-07", "If the card with miracle leaves your hand before the triggered ability resolves, you won't be able to cast it using its miracle ability.")
        ruling("2022-10-07", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a miracle cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2022-10-07", "You still draw the card, whether you use the miracle ability or not. Any ability that triggers whenever you draw a card, for example, will trigger. If you don't cast the card using its miracle ability, it will remain in your hand.")
        ruling("2022-10-07", "Miracle is an alternative cost to cast the spell with miracle. It can't be combined with other alternative costs, such as casting a spell \"without paying its mana cost.\"")
        ruling("2022-10-07", "It's important to reveal a card with miracle before it is mixed with the other cards in your hand.")
        ruling("2022-10-07", "You can cast a card for its miracle cost only as the miracle triggered ability resolves. If you don't want to cast it at that time (or you can't cast it, perhaps because there are no legal targets available), you won't be able to cast it later for the miracle cost.")
        ruling("2022-10-07", "You can reveal and cast a card with miracle on any turn, not just your own, if it's the first card you've drawn that turn.")
        ruling("2024-01-12", "If you have fewer than six cards in your library or if Triumph of Saint Katherine isn't in your graveyard as the triggered ability resolves, no cards will be exiled and the ability will do nothing.")
    }
}
