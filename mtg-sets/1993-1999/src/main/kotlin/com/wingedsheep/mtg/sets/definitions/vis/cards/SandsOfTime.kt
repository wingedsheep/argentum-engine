package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val SandsOfTime = card("Sands of Time") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Each player skips their untap step.\n" +
        "At the beginning of each player's upkeep, that player simultaneously untaps each tapped artifact, " +
        "creature, and land they control and taps each untapped artifact, creature, and land they control."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.UNTAP_STEP, Player.Each)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachPlayer(Player.TriggeringPlayer, Effects.Pipeline {
            val permanents = GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land
            // Snapshot both groups before either tap state changes.
            val tapped = gather(CardSource.BattlefieldMatching(permanents.tapped(), player = Player.You))
            val untapped = gather(CardSource.BattlefieldMatching(permanents.untapped(), player = Player.You))
            run(Effects.TapCollection(tapped, tap = false))
            run(Effects.TapCollection(untapped, tap = true))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Paul Lee"
        flavorText = "\"But once, with a magician's help, Time was stopped and Day stood still.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a782ee95-bde4-41f4-a947-b073cc4c1e7c.jpg?1783946972"
        ruling("2009-10-01", "You can tap lands for mana before Sands of Time toggles your permanents. The mana you gain is available during your upkeep step, but it will disappear before your draw step if you don't spend it. You cannot save it to be spent on the card you will draw this turn.")
        ruling("2008-08-01", "Skipping the untap step means that phased out cards won't phase in, and permanents with phasing won't phase out.")
        ruling("2004-10-04", "This card still affects players when it is tapped.")
    }
}
