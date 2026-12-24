package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AuntieOolCursewretch = card("Auntie Ool, Cursewretch") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Goblin Warlock"
    power = 4
    toughness = 4
    oracleText = "Ward—Blight 2. (To blight 2, a player puts two -1/-1 counters on a creature they control.)\n" +
        "Whenever one or more -1/-1 counters are put on a creature, draw a card if you control that " +
        "creature. If you don't control it, its controller loses 1 life."

    keywordAbility(KeywordAbility.Ward(WardCost.Blight(2)))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).getsCounters(CounterType.MINUS_ONE_MINUS_ONE)
        effect = Effects.If(
            Conditions.PlayerIs(Player.ControllerOfTriggeringEntity, Player.You),
            then = Effects.DrawCards(1),
            otherwise = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.ControllerOfTriggeringEntity))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Daniel Zrom"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a2e4252-9fbc-4d43-8935-db2cafaa7b5f.jpg?1783904606"
        ruling("2025-11-17", "All of the -1/-1 counters must be put on a single creature. You can't choose to split them up between multiple creatures.")
        ruling("2025-11-17", "Once you've announced that you're casting a spell or activating an ability, players can't take actions until you've finished doing so. Notably, opponents can't try to destroy or otherwise remove your creatures to stop you from blighting as part of paying the cost of that spell or ability.")
        ruling("2025-11-17", "If a creature has +1/+1 counters and -1/-1 counters on it, state-based actions remove the same number of each so that it has only one kind of those counters on it. For example, if a creature has three +1/+1 counters on it and two -1/-1 counters are put on it, state-based actions will remove two of each of those kinds of counters, leaving the creature with just one +1/+1 counter.")
        ruling("2025-11-17", "The creature you choose to put -1/-1 counters on doesn't have to have enough toughness to survive the process. For example, if you blight 2, you can choose to put the counters on a 1/1 creature you control.")
        ruling("2025-11-17", "If a creature that has +1/+1 counters on it receives enough -1/-1 counters to cause it to be destroyed by lethal damage or put into its owner's graveyard for having 0 or less toughness, effects that refer to the counters on that creature when it died will see all of those +1/+1 and -1/-1 counters.")
        ruling("2025-11-17", "If you can't place -1/-1 counters on any creatures you control (probably because you control no creatures), you can't choose to blight.")
    }
}
