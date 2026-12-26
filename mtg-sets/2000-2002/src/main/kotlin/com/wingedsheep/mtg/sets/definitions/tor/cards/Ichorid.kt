package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ichorid — Torment #65
 * {3}{B} · Creature — Horror · 3/1
 *
 * Haste
 * At the beginning of the end step, sacrifice this creature.
 * At the beginning of your upkeep, if this card is in your graveyard, you may exile a black creature
 * card other than this card from your graveyard. If you do, return this card to the battlefield.
 *
 * The card to exile is chosen as the ability resolves (CR 608.2d), and may be another Ichorid. The
 * intervening "if" is checked again then (CR 603.4), so an Ichorid already exiled by another's ability
 * exiles nothing.
 */
val Ichorid = card("Ichorid") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 3
    toughness = 1
    oracleText = "Haste\n" +
        "At the beginning of the end step, sacrifice this creature.\n" +
        "At the beginning of your upkeep, if this card is in your graveyard, you may exile a black creature " +
        "card other than this card from your graveyard. If you do, return this card to the battlefield."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = SacrificeSelfEffect
        description = "At the beginning of the end step, sacrifice this creature."
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInZone(Zone.GRAVEYARD)
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Pipeline {
                    val fodder = gather(
                        CardSource.FromZone(
                            Zone.GRAVEYARD,
                            Player.You,
                            GameObjectFilter.Creature.withColor(Color.BLACK).notSourceItself(),
                        )
                    )
                    // Named: the "if you do" check below reads it from outside the pipeline.
                    val toExile = chooseExactly(
                        1,
                        from = fodder,
                        prompt = "Choose a black creature card to exile from your graveyard",
                        selectedLabel = "Exile",
                        name = "toExile",
                    )
                    exile(toExile)
                },
                then = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self),
                successCriterion = SuccessCriterion.CollectionNonEmpty("toExile", min = 1),
            ),
            descriptionOverride = "You may exile a black creature card other than this card from your graveyard. " +
                "If you do, return this card to the battlefield.",
        )
        description = "At the beginning of your upkeep, if this card is in your graveyard, you may exile a black " +
            "creature card other than this card from your graveyard. If you do, return this card to the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97431dca-54ca-47ef-ab00-943140e8e758.jpg?1783945155"
        ruling(
            "2016-06-08",
            "If multiple Ichorids are in your graveyard, you can't exile the same creature card to return each " +
                "of them to the battlefield."
        )
        ruling(
            "2016-06-08",
            "If one Ichorid's ability exiles another, the exiled Ichorid's ability can't return it to the " +
                "battlefield."
        )
    }
}
