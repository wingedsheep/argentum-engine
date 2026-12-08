package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Malfegor
 * {2}{B}{B}{R}{R}
 * Legendary Creature — Demon Dragon
 * 6/6
 *
 * Flying
 * When Malfegor enters, discard your hand. Each opponent sacrifices a creature of their choice
 * for each card discarded this way.
 *
 * Gather → Discard: the whole hand is gathered and discarded, and the edict count reads that
 * gathered collection's size, so it is the number of cards discarded this way (zero on an empty
 * hand). Every opponent's sacrifice is one simultaneous event.
 */
val Malfegor = card("Malfegor") {
    manaCost = "{2}{B}{B}{R}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Demon Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\nWhen Malfegor enters, discard your hand. Each opponent sacrifices a creature of " +
        "their choice for each card discarded this way."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            discard(hand)
            run(
                Effects.Sacrifice(
                    GameObjectFilter.Creature,
                    hand.count,
                    EffectTarget.PlayerRef(Player.EachOpponent),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "117"
        artist = "Jason Chan"
        flavorText = "A demon cannot be trusted, and a dragon will not be ruled."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e84de2e-3676-4112-823b-549c4d132280.jpg?1783942467"
        ruling("2017-11-17", "Malfegor's ability is not optional. You must discard your entire hand no matter how many creatures your opponents control.")
        ruling("2017-11-17", "After you discard your hand and the number of creatures each opponent must sacrifice has been determined, each opponent in turn order, starting with the player whose turn it is if that player is your opponent, chooses which creatures they will sacrifice, then all the chosen creatures are all sacrificed at the same time.")
    }
}
