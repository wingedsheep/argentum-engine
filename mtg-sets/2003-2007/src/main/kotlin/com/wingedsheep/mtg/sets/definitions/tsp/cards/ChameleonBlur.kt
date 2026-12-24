package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chameleon Blur
 * {3}{G}
 * Instant
 * Prevent all damage that creatures would deal to players this turn.
 *
 * One shield per player, each covering every matching source, judged as the damage would be dealt.
 * "Creatures" are permanents, so `onBattlefield()` leaves out a creature *card's* ability from a
 * hand or graveyard; a creature that has left still counts, by its last known information.
 */
val ChameleonBlur = card("Chameleon Blur") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Prevent all damage that creatures would deal to players this turn."

    spell {
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.PreventDamage(
                target = EffectTarget.PlayerRef(Player.You),
                sources = PreventionSourceFilter.Matching(GameObjectFilter.Creature.onBattlefield()),
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "192"
        artist = "Anthony S. Waters"
        flavorText = "\"Sometimes the best plan is neither fighting nor running.\"\n—Freyalise"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d506b1c-f329-4e07-8926-a87b4abf16a7.jpg?1783943213"
    }
}
