package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SongOfBlood = card("Song of Blood") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Mill four cards. Whenever a creature attacks this turn, it gets +1/+0 until end of turn for each " +
        "creature card put into your graveyard this way."

    spell {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(4, isMill = true))
            val milled = moveTracked(cards, CardDestination.ToZone(Zone.GRAVEYARD))
            // A replacement may have moved a milled card to exile instead.
            val creatures = filter(milled, GameObjectFilter.Creature.currentlyIn(Zone.GRAVEYARD))
            run(Effects.CreateDelayedTrigger(
                trigger = Triggers.a(GameObjectFilter.Creature).attacks(),
                effect = Effects.ModifyStats(creatures.count, DynamicAmounts.fixed(0), EffectTarget.TriggeringEntity)
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Eric Peterson"
        flavorText = "Purraj sang slaughter and danced death."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/4497a1d7-6604-4f2d-9484-1f1d77a6228f.jpg?1783946985"
        ruling("2004-10-04", "If a creature attacks more than once in a turn, it gets the bonus each time.")
    }
}
