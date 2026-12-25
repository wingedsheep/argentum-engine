package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheBestOfBothWorlds = card("The Best of Both Worlds") {
    manaCost = "{4}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Assimilate target nonartifact creature an opponent controls. (Gain control of it and put a " +
        "+1/+1 counter on it. It's a Borg artifact creature and loses all other creature types.)\n" +
        "II — Artifact creatures you control get +2/+2 until end of turn.\n" +
        "III — Exile the Borg assimilated with this Saga, then return it to the battlefield under its " +
        "owner's control."

    sagaChapter(1) {
        val t = target(TargetFilter(GameObjectFilter.Creature.opponentControls().nonartifact()))
        effect = Effects.Pipeline {
            val assimilated = gather(CardSource.Entity(t))
            run(Effects.RecordSourceObjects(assimilated, "assimilated"))
            run(Effects.GainControl(t))
            run(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t))
            run(Effects.AddCardType("ARTIFACT", t))
            run(Effects.LoseAllCreatureTypes(t, Duration.Permanent))
            run(Effects.AddCreatureType("Borg", t))
        }
    }

    sagaChapter(2) {
        effect = Patterns.Group.modifyStatsForAll(2, 2, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    sagaChapter(3) {
        effect = Effects.Pipeline {
            val assimilated = gather(CardSource.SourceLinkedBattlefield("assimilated"))
            val exiled = moveTracked(assimilated, CardDestination.ToZone(Zone.EXILE))
            move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Marko Manev"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3fb0d788-8e6a-4109-bd0a-d245866a6dcb.jpg?1793020988"
        ruling("2026-10-07", "If The Best of Both Worlds's first chapter ability assimilated more than one creature (usually because the ability was copied), its third chapter ability will exile all of the assimilated Borg and then return them all to the battlefield under their owners' control.")
        ruling("2026-10-07", "Auras attached to the exiled permanent will be put into their owners' graveyards. Equipment attached to the exiled permanent will become unattached and remain on the battlefield. Any counters on the exiled permanent will cease to exist. Once the exiled permanent returns, it's considered a new object with no relation to the object that it was.")
        ruling("2026-10-07", "The third chapter ability will exile the permanent assimilated by the first chapter ability, even if it's no longer a Borg, no longer a creature, or no longer under your control at that time.")
        ruling("2026-10-07", "The assimilated creature or creature card loses any other creature types it has, but it keeps any other supertypes, types, and subtypes it has. For example, if a Dryad Arbor (a Land Creature – Forest Dryad) is assimilated, it will be an Artifact Land Creature – Forest Borg.")
    }
}
