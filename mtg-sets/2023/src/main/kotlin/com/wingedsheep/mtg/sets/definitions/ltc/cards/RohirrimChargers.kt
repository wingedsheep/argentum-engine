package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ExertAsItAttacks
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RohirrimChargers = card("Rohirrim Chargers") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Human Knight"
    power = 4
    toughness = 4
    oracleText = "You may exert this creature as it attacks. (It won't untap during your next untap step.)\n" +
        "Whenever you exert a creature, reveal cards from the top of your library until you reveal an " +
        "Equipment card. Put that card onto the battlefield attached to that creature, then put the rest " +
        "on the bottom of your library in a random order."

    staticAbility {
        ability = ExertAsItAttacks()
    }

    triggeredAbility {
        trigger = Triggers.you.exerts(GameObjectFilter.Creature)
        effect = Effects.Pipeline {
            val (equipment, seen) = gatherUntilMatch(GameObjectFilter.Any.withSubtype("Equipment"))
            reveal(seen)
            move(equipment, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), attachTo = EffectTarget.TriggeringEntity)
            toLibraryBottom(exclude(seen, equipment), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "496"
        artist = "Jason Rainville"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/070df7db-bee4-456b-864e-69d493f09dc2.jpg?1783914200"
        ruling("2023-11-03", "You can't exert a creature unless an effect allows you to do so. Similar effects that \"tap and freeze\" a creature or put stun counters on a creature don't exert that creature.")
        ruling("2023-11-03", "You can exert Rohirrim Chargers as you declare it as an attacking creature. You can't do so later in combat, and creatures put onto the battlefield attacking can't be exerted. Any abilities that trigger on exerting an attacking creature will resolve before blockers are declared.")
        ruling("2023-11-03", "If you gain control of another player's creature until end of turn and exert it, it will untap during that player's untap step.")
        ruling("2023-11-03", "If an exerted creature is already untapped during your next untap step (most likely because it had vigilance or an effect untapped it), exert's effect preventing it from untapping expires without having done anything.")
        ruling("2023-11-03", "If the exerted creature is no longer on the battlefield or the Equipment can't legally be attached to that creature, that Equipment will enter the battlefield unattached.")
    }
}
