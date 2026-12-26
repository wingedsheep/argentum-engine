package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OrzhovPontiff = card("Orzhov Pontiff") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Haunt (When this creature dies, exile it haunting target creature.)\n" +
        "When this creature enters or the creature it haunts dies, choose one —\n" +
        "• Creatures you control get +1/+1 until end of turn.\n" +
        "• Creatures you don't control get -1/-1 until end of turn."

    haunt {
        effect = Effects.Modal(
            modes = listOf(
                Mode.noTarget(
                    Patterns.Group.modifyStatsForAll(1, 1, GroupFilter.AllCreaturesYouControl),
                    "Creatures you control get +1/+1 until end of turn.",
                ),
                Mode.noTarget(
                    Patterns.Group.modifyStatsForAll(-1, -1, GroupFilter(GameObjectFilter.Creature.youDontControl())),
                    "Creatures you don't control get -1/-1 until end of turn.",
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2b5813b-955b-469a-b287-65325c589b59.jpg"
        ruling("2006-02-01", "The mode chosen when this creature enters may be different than the mode chosen when the creature it haunts is put into a graveyard.")
    }
}
