package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val TheSeventhDoctor = card("The Seventh Doctor") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 3
    toughness = 6
    oracleText = "Whenever The Seventh Doctor attacks, choose a card in your hand. Defending player guesses whether " +
        "that card's mana value is greater than the number of artifacts you control. If they guessed " +
        "wrong, you may cast it without paying its mana cost. If you don't cast a spell this way, " +
        "investigate. (Create a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val card = chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card for the defending player to guess")
            val cast = CollectionSlot("cast")
            ifNotEmpty(card) {
                run(Effects.PlayerGuessesCondition(
                    condition = Conditions.CompareAmounts(
                        DynamicAmounts.manaValueOf(card), ComparisonOperator.GT,
                        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count()
                    ),
                    prompt = "Is the card's mana value greater than the number of artifacts the attacker controls?",
                    guesser = Chooser.DefendingPlayer
                ))
                ifThen(Conditions.CompareAmounts(DynamicAmounts.storedNumber("guessedRight"), ComparisonOperator.EQ, 0)) {
                    val selected = chooseSpell(card, prompt = "Cast the card without paying its mana cost?")
                    run(Effects.CastFromCollectionWithoutPayingCost(selected, storeCastTo = cast))
                }
            }
            ifThen(Conditions.Not(Conditions.CollectionContainsMatch(cast))) { run(Effects.Investigate()) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "BBC Studios"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8dd6bfb3-1338-4ee6-9281-30a7428200d2.jpg?1783914623"
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "To choose a card in your hand for The Seventh Doctor's ability, take a card in your hand and separate it from the others, face down. Then the defending player guesses whether the mana value of that card is greater than the number of artifacts you control. You do not have to reveal whether they guess right or wrong unless you are casting the card.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If the card you chose has an {X} in its mana cost, the value of X is 0.")
    }
}
