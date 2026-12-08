package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Nulltread Gargantuan — Alara Reborn #102
 * {1}{G}{U} · Creature — Beast · 5/6
 *
 * When this creature enters, put a creature you control on top of its owner's library.
 *
 * The creature isn't targeted (Whitemane Lion shape): it's chosen as the trigger resolves, and the
 * Gargantuan itself is a legal choice — the only one if you control no other creature. The card goes
 * to its owner's library even when you control someone else's creature, since a move to a
 * non-battlefield zone always routes to the card's owner.
 */
val NulltreadGargantuan = card("Nulltread Gargantuan") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 6
    oracleText = "When this creature enters, put a creature you control on top of its owner's library."

    triggeredAbility {
        trigger = Triggers.self.enters()
        description = "When this creature enters, put a creature you control on top of its owner's library."
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature,
                    player = Player.You,
                )
            )
            val chosen = chooseExactly(
                1,
                from = candidates,
                prompt = "Put a creature you control on top of its owner's library",
                useTargetingUI = true
            )
            toLibraryTop(chosen)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Anthony Francisco"
        flavorText = "It crushes all underfoot, yet leaves no trace of its passage—no trampled debris, " +
            "no flattened souls, not even a hoofprint."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a263f594-621e-46af-8561-f7eee565a19a.jpg?1783942419"
        ruling(
            "2009-05-01",
            "Nulltread Gargantuan's ability doesn't target the creature you put on top of its owner's library. " +
                "You don't choose one until the ability resolves. No one can respond to the choice."
        )
        ruling(
            "2009-05-01",
            "If you control no other creatures, you'll have to put Nulltread Gargantuan on top of its owner's library."
        )
    }
}
