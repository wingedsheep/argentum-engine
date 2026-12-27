package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NylaShirshuSleuth = card("Nyla, Shirshu Sleuth") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Mole Beast"
    power = 4
    toughness = 5
    oracleText = "When Nyla enters, exile up to one target creature card from your graveyard. If you do, you lose X " +
        "life and create X Clue tokens, where X is that card's mana value. (A Clue token is an artifact " +
        "with \"{2}, Sacrifice this token: Draw a card.\")\n" +
        "At the beginning of your end step, if you control no Clues, return target card exiled with Nyla to " +
        "its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureInYourGraveyard, optional = true)
        effect = Effects.Pipeline {
            val card = gather(CardSource.ChosenTargets)
            val value = storeNumber(DynamicAmounts.manaValueOf(t)).amount
            val exiled = moveTracked(card, CardDestination.ToZone(Zone.EXILE), linkToSource = true)
            ifNotEmpty(exiled) {
                run(Effects.LoseLife(value, EffectTarget.Controller))
                run(Effects.CreateClue(value))
            }
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.Not(Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Clue")))
        val t = target(TargetFilter(GameObjectFilter.Any.exiledWithSource(), zone = Zone.EXILE))
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Douzen"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4760b87-b109-496a-98d1-353f67c265b8.jpg?1783904823"
        ruling("2025-10-02", "Creating a Clue token this way isn't the same thing as investigating. Notably, an ability that triggers whenever you investigate won't trigger because of creating a Clue token this way.")
        ruling("2025-10-02", "Clue tokens are artifact tokens with \"{2}, Sacrifice this token: Draw a card.\"")
        ruling("2025-10-02", "Nyla, Shirshu Sleuth's second ability has an \"intervening 'if' clause.\" That means the ability won't trigger at all unless you control no Clues at the beginning of your end step, and the ability will do nothing if you control a Clue by the time it resolves.")
        ruling("2025-10-02", "If Nyla leaves the battlefield before you return the card to your hand with the last ability, the card remains exiled without a way to return it to its owner's hand. If Nyla returns to the battlefield as a new object (such as if you airbend it and cast it again), it doesn't maintain connection to cards exiled by Nyla previously, and they cannot be targeted to return by the current Nyla.")
    }
}
