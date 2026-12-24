package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ImotekhTheStormlord = card("Imotekh the Stormlord") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Necron"
    power = 3
    toughness = 3
    oracleText = "Phaeron — Whenever one or more artifact cards leave your graveyard, create two 2/2 black Necron " +
        "Warrior artifact creature tokens.\n" +
        "Grand Strategist — At the beginning of combat on your turn, another target artifact creature you " +
        "control gets +2/+2 and gains menace until end of turn."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Artifact).leaveYourGraveyard()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            creatureTypes = setOf("Necron", "Warrior"),
            colors = setOf(Color.BLACK),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/0/b/0b7f1064-04aa-4b32-adc5-f7733e056287.jpg?1783920661"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter(GameObjectFilter.ArtifactCreature.youControl()).other())
        effect = Effects.ModifyStats(2, 2, t) then Effects.GrantKeyword(Keyword.MENACE, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/286ff901-1faf-4a02-a37a-fa165989112f.jpg?1783920952"
        ruling("2022-10-07", "If multiple artifact cards leave your graveyard at the same time, the first ability triggers only once, and you will create only two tokens.")
    }
}
