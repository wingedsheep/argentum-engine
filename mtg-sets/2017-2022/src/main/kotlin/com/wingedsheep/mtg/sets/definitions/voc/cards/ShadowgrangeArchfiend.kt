package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.references.Player

val ShadowgrangeArchfiend = card("Shadowgrange Archfiend") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 8
    toughness = 4
    oracleText = "When this creature enters, each opponent sacrifices a creature with the greatest power among " +
        "creatures they control. You gain life equal to the greatest power among creatures sacrificed this " +
        "way.\n" +
        "Madness—{2}{B}, Pay 8 life. (If you discard this card, discard it into exile. When you do, cast " +
        "it for its madness cost or put it into your graveyard.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachOpponent) {
                val creatures = gather(GameObjectFilter.Creature, Player.You)
                chooseExactly(
                    1, filter(creatures, CollectionFilter.GreatestPower),
                    prompt = "Choose a creature with the greatest power to sacrifice",
                    useTargetingUI = true
                )
            }
            sacrifice(chosen)
            run(Effects.GainLife(DynamicAmounts.greatestPowerSacrificedThisWay()))
        }
    }

    madness("{2}{B}", payLife = 8)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Oleksandr Kozachenko"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de4e445f-4d54-44a8-a5f5-ef02b3d57251.jpg?1783925001"
        ruling("2021-11-19", "If a player controls more than one creature tied for the greatest power among creatures they control while Shadowgrange Archfiend's first ability is resolving, that player chooses which one of those creatures to sacrifice.")
        ruling("2022-12-08", "If you discard a card with madness to pay the cost of a spell or activated ability, that card's madness triggered ability (and the spell that card becomes, if you choose to cast it) will resolve before the spell or ability the discard paid for.")
        ruling("2022-12-08", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a madness cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2022-12-08", "Madness works independently of why you're discarding the card. You could discard it to pay a cost, because a spell or ability tells you to, or because you have too many cards in your hand during your cleanup step. You can't discard a card with madness just because you want to, though.")
        ruling("2022-12-08", "A card with madness that's discarded counts as having been discarded even though it's put into exile rather than a graveyard. If it was discarded to pay a cost, that cost is still paid. Abilities that trigger when a card is discarded will still trigger.")
        ruling("2022-12-08", "Cards are discarded in a Magic game only from a player's hand. Effects that put cards into a player's graveyard from anywhere else do not cause those cards to be discarded.")
        ruling("2022-12-08", "If you choose not to cast a card with madness when the madness triggered ability resolves, it's put into your graveyard. Madness doesn't give you another chance to cast it later.")
        ruling("2022-12-08", "If you discard a card with madness while a spell or ability is resolving, it moves immediately to exile. Continue resolving that spell or ability, noting that the card you discarded is not in your graveyard at this time. Its madness triggered ability will be placed onto the stack once that spell or ability has completely resolved.")
        ruling("2022-12-08", "A spell cast for its madness cost is put onto the stack like any other spell. It can be countered, copied, and so on. As it resolves, it's put onto the battlefield if it's a permanent card or into its owner's graveyard if it's an instant or sorcery card.")
        ruling("2022-12-08", "Casting a spell with madness ignores the timing rules based on the card's card type. For example, you can cast a sorcery with madness if you discard it during an opponent's turn.")
    }
}
