package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.evolve
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val RayFilletWaveWarrior = card("Ray Fillet, Wave Warrior") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Fish Mutant"
    power = 0
    toughness = 2
    oracleText = "Flying\n" +
        "Evolve (Whenever a creature you control enters, if that creature has greater power or toughness than this creature, put a +1/+1 counter on this creature.)\n" +
        "Whenever a creature you control with a counter on it deals combat damage to a player, draw a card."

    keywords(Keyword.FLYING)

    evolve()

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withAnyCounter()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/796c1b1c-c701-4c7e-922b-0964f04e03a6.jpg?1783904171"
        ruling("2026-01-27", "When comparing the stats of the two creatures for evolve, you always compare power to power and toughness to toughness.")
        ruling("2026-01-27", "When comparing the stats as the evolve ability resolves, it's possible that the stat that's greater changes from power to toughness or vice versa. If this happens, the ability will still resolve and you'll put a +1/+1 counter on the creature with evolve. For example, if you control a 2/2 creature with evolve and a 1/3 creature you control enters, its toughness is greater, so evolve will trigger. In response, the 1/3 creature gets +2/-2. When the evolve trigger tries to resolve, its power is greater. You'll put a +1/+1 counter on the creature with evolve.")
        ruling("2026-01-27", "Whenever a creature you control enters check its power and toughness against the power and toughness of the creature with evolve. If neither stat of the new creature is greater, evolve won't trigger at all.")
        ruling("2026-01-27", "If multiple creatures enter at the same time, evolve may trigger multiple times, although the stat comparison will take place each time one of those abilities tries to resolve. For example, if you control a 2/2 creature with evolve and two 3/3 creatures you control enter, evolve will trigger twice. The first ability will resolve and put a +1/+1 counter on the creature with evolve. When the second ability tries to resolve, neither the power nor the toughness of the new creature is greater than that of the creature with evolve, so that ability does nothing.")
        ruling("2026-01-27", "If evolve triggers, the stat comparison will happen again when the ability tries to resolve. If neither stat of the new creature is greater, the ability will do nothing. If the creature that entered the battlefield leaves the battlefield before evolve tries to resolve, use its last known power and toughness to compare the stats.")
        ruling("2026-01-27", "If a creature enters with +1/+1 counters on it, consider those counters when determining if evolve will trigger. For example, a 1/1 creature that enters with two +1/+1 counters on it will cause the evolve ability of a 2/2 creature to trigger.")
    }
}
