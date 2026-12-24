package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.evolve
import com.wingedsheep.sdk.dsl.evolveTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TyranidPrime = card("Tyranid Prime") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Tyranid"
    power = 0
    toughness = 4
    oracleText = "Evolve (Whenever a creature you control enters, if that creature has greater power or toughness " +
        "than this creature, put a +1/+1 counter on this creature.)\n" +
        "Synapse Creature — Other creatures you control have evolve."

    evolve()

    staticAbility {
        ability = GrantTriggeredAbility(ability = evolveTriggeredAbility(), filter = GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "145★"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d79ca81-3841-4d32-a981-ec17a4c8da05.jpg?1783920831"
        ruling("2022-10-07", "If a creature enters the battlefield with +1/+1 counters on it, consider those counters when determining if evolve will trigger. For example, a 1/1 creature that enters the battlefield with two +1/+1 counters on it will cause the evolve ability of a 2/2 creature to trigger.")
        ruling("2022-10-07", "Whenever a creature enters the battlefield under your control, check its power and toughness against the power and toughness of the creature with evolve. If neither stat of the new creature is greater, evolve won't trigger at all.")
        ruling("2022-10-07", "Multiple instances of evolve trigger separately and, similar to above, the stat comparison takes place for each one independently as they try to resolve.")
        ruling("2022-10-07", "If evolve triggers, the stat comparison will happen again when the ability tries to resolve. If neither stat of the new creature is greater, the ability will do nothing. If the creature that entered the battlefield leaves the battlefield before evolve tries to resolve, use its last known power and toughness to compare the stats.")
        ruling("2022-10-07", "When comparing the stats of the two creatures for evolve, you always compare power to power and toughness to toughness.")
        ruling("2022-10-07", "If multiple creatures enter the battlefield at the same time, evolve may trigger multiple times, although the stat comparison will take place each time one of those abilities tries to resolve. For example, if you control a 2/2 creature with evolve and two 3/3 creatures enter the battlefield, evolve will trigger twice. The first ability will resolve and put a +1/+1 counter on the creature with evolve. When the second ability tries to resolve, neither the power nor the toughness of the new creature is greater than that of the creature with evolve, so that ability does nothing.")
        ruling("2022-10-07", "When comparing the stats as the evolve ability resolves, it's possible that the stat that's greater changes from power to toughness or vice versa. If this happens, the ability will still resolve and you'll put a +1/+1 counter on the creature with evolve. For example, if you control a 2/2 creature with evolve and a 1/3 creature enters the battlefield under your control, its toughness is greater so evolve will trigger. In response, the 1/3 creature gets +2/-2. When the evolve trigger tries to resolve, its power is greater. You'll put a +1/+1 counter on the creature with evolve.")
    }
}
