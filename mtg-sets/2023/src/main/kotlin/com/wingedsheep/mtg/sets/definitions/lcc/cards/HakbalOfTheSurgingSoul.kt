package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.RepeatCondition

val HakbalOfTheSurgingSoul = card("Hakbal of the Surging Soul") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Merfolk Scout"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, each Merfolk creature you control explores. (Reveal the " +
        "top card of your library. Put that card into your hand if it's a land. Otherwise, put a +1/+1 " +
        "counter on the exploring creature, then put the card back or put it into your graveyard.)\n" +
        "Whenever Hakbal attacks, you may put a land card from your hand onto the battlefield. If you " +
        "don't, draw a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline(descriptionOverride = "Each Merfolk creature you control explores") {
            // One at a time, in the order you choose: each next pick is made knowing what the last one revealed.
            repeatAccumulating { explored ->
                val waiting = exclude(gather(GameObjectFilter.Creature.youControl().withSubtype("Merfolk")), explored)
                val next = chooseExactly(1, waiting, prompt = "Choose which Merfolk explores next", useTargetingUI = true)
                ifNotEmpty(next) { run(Effects.Explore(next.asTarget)) }
                next to RepeatCondition.WhileCondition(whenMatches(exclude(waiting, next)))
            }
        }
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            run(Patterns.Hand.putFromHand(GameObjectFilter.Land))
            ifThen(Conditions.Not(Conditions.CollectionContainsMatch(Patterns.Hand.putFromHandCards))) {
                run(Effects.DrawCards(1))
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Tyler Walpole"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e738e675-4fd1-4bc3-97f5-71d0e2fc3f2e.jpg?1783913937"
        ruling("2023-11-10", "If no card is revealed, most likely because that player's library is empty, the exploring creature receives a +1/+1 counter.")
        ruling("2023-11-10", "If an ability instructs a creature to explore, its controller reveals the top card of their library. If it's a land card, they'll put it into their hand. Otherwise, they'll put a +1/+1 counter on that creature, then choose to either leave that card on top of their library or put it into their graveyard.")
        ruling("2023-11-10", "Each of your Merfolk creatures will explore during the resolution of Hakbal of the Surging Soul's first ability. Players won't be able to respond between the explores.")
        ruling("2023-11-10", "If a resolving spell or ability instructs a specific creature to explore but that creature has left the battlefield, the creature still explores. If you reveal a nonland card this way, you won't put a +1/+1 counter on anything, but you may put the revealed card into your graveyard. Effects that trigger \"whenever a creature explores\" trigger as appropriate.")
        ruling("2023-11-10", "In some unusual cases, noncreature permanents may explore. For example, if the creature card returned by Defossilize is somehow not a creature once it's on the battlefield, it can still explore. You'll take all the same actions, and you may end up putting a +1/+1 counter on the permanent. (Note that some effects target a creature, and those effects would still require a legal target to have it explore.)")
        ruling("2023-11-10", "Once an ability that causes a creature to explore begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the exploring creature after you reveal a nonland card but before it receives a counter.")
        ruling("2023-11-10", "If you control multiple Merfolk, you choose the order in which they explore. Make sure it's clear which Merfolk is exploring before you reveal any cards.")
        ruling("2023-11-10", "Some spells or abilities might cause a creature to explore multiple times in a row. If you reveal a nonland card when a creature explores and leave it on top of your library, then the creature explores again immediately afterwards, you'll reveal the same card again.")
    }
}
