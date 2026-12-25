package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ExiledSpellRider
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val RiverSongsDiary = card("River Song's Diary") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "Imprint — Whenever a player casts an instant or sorcery spell from their hand, exile it instead " +
        "of putting it into a graveyard as it resolves.\n" +
        "At the beginning of your upkeep, if there are four or more cards exiled with this artifact, " +
        "choose one of them at random. You may cast it without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(
            GameObjectFilter.Instant or GameObjectFilter.Sorcery,
            requires = setOf(SpellCastPredicate.CastFromZone(Zone.HAND))
        )
        effect = Effects.MarkSpellExileOnResolve(ExiledSpellRider.LINK_TO_SOURCE)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.linkedExileCardCount(), ComparisonOperator.GTE, 4)
        effect = Effects.Pipeline {
            val card = chooseRandom(1, gather(CardSource.FromLinkedExile()))
            castOneForFree(card)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "182"
        artist = "Tatiana Veryayskaya"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96476a30-72b0-4f91-9d2d-85fc196f89c5.jpg?1783914615"
        ruling("2023-10-13", "You cast the spell as part of the resolution of the last ability. You can't wait and cast the spell at a later time.")
    }
}
