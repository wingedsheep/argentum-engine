package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Stormfront Riders — Planar Chaos #20
 * {4}{W} · Creature — Human Soldier · 4/3
 *
 * Flying
 * When this creature enters, return two creatures you control to their owner's hand.
 * Whenever this creature or another creature is returned to your hand from the battlefield, create
 * a 1/1 white Soldier creature token.
 *
 * - The bounce doesn't target (Dust Elemental shape): both creatures are chosen as the trigger
 *   resolves, the Riders are a legal choice, and they leave together.
 * - "Your hand" is about ownership, not control: a permanent always goes to its owner's hand, so the
 *   last trigger filters on creatures you own, whoever controlled them. It looks back, so the Riders
 *   see their own return and that of a creature returned alongside them.
 */
val StormfrontRiders = card("Stormfront Riders") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, return two creatures you control to their owner's hand.\n" +
        "Whenever this creature or another creature is returned to your hand from the battlefield, " +
        "create a 1/1 white Soldier creature token."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        description = "When this creature enters, return two creatures you control to their owner's hand."
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature,
                    player = Player.You,
                )
            )
            val bounced = chooseExactly(
                2,
                from = candidates,
                prompt = "Return two creatures you control to their owner's hand",
                useTargetingUI = true
            )
            toHand(bounced)
        }
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByYou()).leaves(to = Zone.HAND)
        description = "Whenever this creature or another creature is returned to your hand from the " +
            "battlefield, create a 1/1 white Soldier creature token."
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/d/6/d6090f44-034f-4069-a328-5c81ab774cea.jpg?1783927698",
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de5e892e-d321-436f-81a6-73975e65b45c.jpg?1783943167"
        ruling("2021-03-19", "You may return Stormfront Riders itself to its owner's hand as its triggered ability resolves. If you don't control two other creatures, you must return it.")
        ruling("2021-03-19", "If you control only one creature as the triggered ability resolves, you return it to its owner's hand.")
        ruling("2021-03-19", "The ability of Stormfront Riders doesn't target any creatures. Because of this, no player may take action between the time you choose the creature to return and the time you return it.")
        ruling("2021-03-19", "A token you own that's returned to your hand moves to your hand before it ceases to exist. This will cause the last ability of Stormfront Riders to trigger.")
        ruling("2021-03-19", "If Stormfront Riders and another creature are returned to your hand at the same time, its last ability triggers for each of them.")
        ruling("2009-10-01", "A token's owner is the player who created it.")
    }
}
