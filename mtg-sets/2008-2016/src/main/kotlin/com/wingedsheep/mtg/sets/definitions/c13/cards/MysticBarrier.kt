package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection

val MysticBarrier = card("Mystic Barrier") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters and at the beginning of your upkeep, choose left or right.\n" +
        "Each player may attack only the nearest opponent in the last chosen direction and planeswalkers " +
        "controlled by that opponent."

    val chooseDirection = Effects.ChooseAction(
        SeatDirection.entries.map { side ->
            EffectChoice(side.label, Effects.NoteNumberForSource(DynamicAmounts.fixed(side.note)))
        }
    )
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = chooseDirection
        description = "When this enchantment enters, choose left or right."
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = chooseDirection
        description = "At the beginning of your upkeep, choose left or right."
    }

    // A choice changes which restriction applies. Before the first choice neither applies.
    for (side in SeatDirection.entries) {
        staticAbility {
            condition = Conditions.CompareAmounts(
                DynamicAmounts.castChoice(ChoiceSlot.NOTED_NUMBER), ComparisonOperator.EQ, side.note,
            )
            ability = CantAttackUnless(
                condition = Conditions.PlayerIs(
                    Player.DefendingPlayer,
                    Player.Neighbor(side, from = Player.ControllerOfIterationEntity, opponentsOnly = true),
                ),
                filter = GroupFilter.AllCreatures,
                excludedDefenderTypes = setOf(CardType.BATTLE),
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffb70bd4-e876-4242-b5b4-bb7493710f0f.jpg?1783939689"
        ruling("2013-10-17", "If two Mystic Barriers are on the battlefield with two different chosen directions, you may not attack a player or planeswalker unless that player or the controller of that planeswalker is the opponent seated nearest you in both directions. (This happens most often in two-player games.)")
        ruling("2013-10-17", "Mystic Barrier doesn’t affect creatures that enter the battlefield attacking.")
        ruling("2013-10-17", "Mystic Barrier affects only what players and planeswalkers each player may attack with creatures they control. It doesn’t affect what players may be targeted by spells or abilities or other interactions.")
        ruling("2013-10-17", "In some formats, you may need to disregard teammates sitting between you and the opponent seated nearest you in the chosen direction. In formats like Emperor, other rules may prohibit you from attacking that player.")
    }
}
