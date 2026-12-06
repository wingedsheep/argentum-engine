package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Scrib Nibblers
 * {2}{B}
 * Creature — Rat
 * 1/1
 * {T}: Exile the top card of target player's library. If it's a land card, you gain 1 life.
 * Landfall — Whenever a land you control enters, you may untap this creature.
 *
 * The exiled card is held in the pipeline's collection, so the land check reads the card that was
 * actually exiled (an empty library gathers nothing: no exile, no life). Landfall is Tideforce
 * Elemental's optional self-untap.
 */
val ScribNibblers = card("Scrib Nibblers") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 1
    toughness = 1
    oracleText = "{T}: Exile the top card of target player's library. If it's a land card, you gain 1 life.\n" +
        "Landfall — Whenever a land you control enters, you may untap this creature."

    activatedAbility {
        cost = Costs.Tap
        val victim = target(Targets.Player)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, victim.asPlayer))
            exile(top)
            ifNotEmpty(top, GameObjectFilter.Land) {
                run(Effects.GainLife(1))
            }
        }
        description = "{T}: Exile the top card of target player's library. If it's a land card, you gain 1 life."
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4170ddd3-53bd-4ec7-82c0-4fb48f400aa5.jpg?1783942053"
    }
}
