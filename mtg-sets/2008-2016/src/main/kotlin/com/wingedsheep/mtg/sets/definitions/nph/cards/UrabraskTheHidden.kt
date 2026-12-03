package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Urabrask the Hidden
 * {3}{R}{R}
 * Legendary Creature — Phyrexian Praetor
 * 4/4
 *
 * Creatures you control have haste.
 * Creatures your opponents control enter tapped.
 *
 * The tap clause is the global [PermanentsEnterTapped] replacement (Authority of the Consuls'
 * shape). A creature entering in the same event as Urabrask isn't affected (2017-11-17 ruling):
 * the entry kernel skips replacements whose source entered in that simultaneous event.
 */
val UrabraskTheHidden = card("Urabrask the Hidden") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Phyrexian Praetor"
    power = 4
    toughness = 4
    oracleText = "Creatures you control have haste.\n" +
        "Creatures your opponents control enter tapped."

    // Creatures you control have haste.
    staticAbility {
        ability = GrantKeyword(
            keyword = Keyword.HASTE,
            filter = GroupFilter(GameObjectFilter.Creature.youControl())
        )
    }

    // Creatures your opponents control enter tapped.
    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.opponentControls(),
                to = Zone.BATTLEFIELD,
            )
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "98"
        artist = "Brad Rigney"
        flavorText = "When the Mirran resistance arrived, the furnace dwellers looked to Urabrask for guidance. " +
            "His decree stunned the others: \"Let them be.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b06fcab2-891e-4fa3-8583-068ba56c2e27.jpg?1783941305"
        ruling("2017-11-17", "Urabrask the Hidden gives itself haste while it's on the battlefield.")
        ruling(
            "2017-11-17",
            "If a creature an opponent controls enters the battlefield at the same time that Urabrask the Hidden " +
                "enters the battlefield under your control, Urabrask's effect doesn't apply to your opponent's creature."
        )
    }
}
