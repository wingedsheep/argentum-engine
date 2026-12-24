package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BarretAvalancheLeader = card("Barret, Avalanche Leader") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Rebel"
    power = 4
    toughness = 4
    oracleText = "Reach\n" +
        "Avalanche! — Whenever an Equipment you control enters, create a 2/2 red Rebel creature token.\n" +
        "At the beginning of combat on your turn, attach up to one target Equipment you control to target " +
        "Rebel you control."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.youControl().withSubtype("Equipment")).enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Rebel"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/6/a/6afbbdad-aeed-428a-b840-c33f59a18d0b.jpg?1783906141"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val first = target(TargetFilter(GameObjectFilter.Artifact.youControl().withSubtype("Equipment")), optional = true)
        val second = target(TargetFilter(GameObjectFilter.Creature.youControl().withSubtype("Rebel")))
        effect = Effects.AttachTargetEquipmentToCreature(first, second)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Jana Schirmer & Matthias Verhasselt"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e37fd36-84f0-4869-bfae-da4b97c9725d.jpg?1783906346"
        ruling("2025-06-06", "You can't use Barret's last ability to try to attach an Equipment to a Rebel if that Equipment can't legally be attached to that Rebel.")
    }
}
