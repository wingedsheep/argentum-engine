package com.wingedsheep.mtg.sets.definitions.mh3.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArcboundCondor = card("Arcbound Condor") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Bird"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "Modular 3 (This creature enters with three +1/+1 counters on it. When it dies, you may " +
        "put its +1/+1 counters on target artifact creature.)\n" +
        "Whenever another artifact you control enters, target creature an opponent controls gets " +
        "-1/-1 until end of turn."

    keywords(Keyword.FLYING)
    modular(3)

    triggeredAbility {
        val creatureOpponentControls = target(TargetFilter.CreatureOpponentControls)
        trigger = Triggers.another(GameObjectFilter.Artifact.youControl()).enters()
        effect = Effects.ModifyStats(-1, -1, creatureOpponentControls)
        description = "Whenever another artifact you control enters, target creature an opponent " +
            "controls gets -1/-1 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "81"
        artist = "Michele Giorgi"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7995b44-7932-4d28-9a4c-a32ba35c60d7.jpg?1783911284"

        ruling(
            "2024-06-07",
            "If this creature gets enough -1/-1 counters put on it to cause it to go to the " +
                "graveyard, modular will put a number of +1/+1 counters on the target artifact " +
                "creature equal to the number of +1/+1 counters on this creature before it left " +
                "the battlefield."
        )
    }
}
