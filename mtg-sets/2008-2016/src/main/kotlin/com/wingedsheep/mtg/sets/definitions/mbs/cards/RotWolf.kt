package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Rot Wolf — Mirrodin Besieged #90
 * {2}{G} · Creature — Phyrexian Wolf · 2/2
 *
 * Infect
 * Whenever a creature dealt damage by Rot Wolf this turn dies, you may draw a card.
 *
 * Infect damage is still damage dealt by Rot Wolf (it only changes the damage's form), so a
 * creature that dies to the -1/-1 counters it left triggers the ability.
 */
val RotWolf = card("Rot Wolf") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Wolf"
    power = 2
    toughness = 2
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "Whenever a creature dealt damage by Rot Wolf this turn dies, you may draw a card."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        optional = true
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a81dfcf-a7c4-41a4-b1e9-b9e9c3f75742.jpg?1783941373"
        ruling(
            "2011-06-01",
            "If Rot Wolf and a creature dealt damage by Rot Wolf go to the graveyard at the same time, " +
                "Rot Wolf's ability will trigger."
        )
    }
}
