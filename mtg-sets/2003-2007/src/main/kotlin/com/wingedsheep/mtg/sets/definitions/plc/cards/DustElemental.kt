package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Dust Elemental — Planar Chaos #5
 * {2}{W}{W} · Creature — Elemental · 6/6
 *
 * Flash
 * Flying; fear
 * When this creature enters, return three creatures you control to their owner's hand.
 *
 * The bounce doesn't target (Whitemane Lion shape): the three are chosen together as the trigger
 * resolves, Dust Elemental itself is a legal choice, and with three or fewer creatures all of them
 * return without a choice.
 */
val DustElemental = card("Dust Elemental") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "Flash\n" +
        "Flying; fear\n" +
        "When this creature enters, return three creatures you control to their owner's hand."

    keywords(Keyword.FLASH, Keyword.FLYING, Keyword.FEAR)

    triggeredAbility {
        trigger = Triggers.self.enters()
        description = "When this creature enters, return three creatures you control to their owner's hand."
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature,
                    player = Player.You,
                )
            )
            val bounced = chooseExactly(
                3,
                from = candidates,
                prompt = "Return three creatures you control to their owner's hand",
                useTargetingUI = true
            )
            toHand(bounced)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/144e9391-f417-464b-8c04-c952193997c7.jpg?1783943170"
        ruling("2016-06-08", "You may return Dust Elemental creature itself to its owner’s hand as its triggered ability resolves. If you don’t control three other creatures, you must return it.")
        ruling("2016-06-08", "The ability of Dust Elemental doesn’t target any creature. Because of this, no player may take action between the time you choose the creature to return and the time you return it.")
    }
}
