package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Stonecloaker — Planar Chaos #19
 * {2}{W} · Creature — Gargoyle · 3/2
 *
 * Flash
 * Flying
 * When this creature enters, return a creature you control to its owner's hand.
 * When this creature enters, exile target card from a graveyard.
 *
 * Two separate enters triggers. The bounce doesn't target (Whitemane Lion shape), so Stonecloaker
 * itself is a legal choice; the graveyard exile does target, and still happens if Stonecloaker left.
 */
val Stonecloaker = card("Stonecloaker") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gargoyle"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "Flying\n" +
        "When this creature enters, return a creature you control to its owner's hand.\n" +
        "When this creature enters, exile target card from a graveyard."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        description = "When this creature enters, return a creature you control to its owner's hand."
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature,
                    player = Player.You,
                )
            )
            val bounced = chooseExactly(
                1,
                from = candidates,
                prompt = "Return a creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(bounced)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val buried = target(TargetFilter.CardInGraveyard)
        effect = Effects.Exile(buried)
        description = "When this creature enters, exile target card from a graveyard."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Tomas Giorello"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7b11cec-de85-4289-a7b4-e8bfdf655130.jpg?1783943167"
        ruling(
            "2021-03-19",
            "You may return Stonecloaker itself to its owner's hand as its first triggered ability " +
                "resolves. If you don't control any other creature, you must return it."
        )
        ruling(
            "2021-03-19",
            "Stonecloaker's first triggered ability doesn't target any creature. Because of this, no " +
                "player may take actions between the time you choose the creature to return and the time you " +
                "return it."
        )
    }
}
