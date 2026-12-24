package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Psychomancer = card("Psychomancer") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron Wizard"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Harbinger of Despair — Whenever this creature or another nontoken artifact you control is put " +
        "into a graveyard from the battlefield or is put into exile from the battlefield, target opponent " +
        "loses 1 life and you gain 1 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.self.dies(), Triggers.self.leaves(to = Zone.EXILE),
            Triggers.another(GameObjectFilter.Artifact.nontoken().youControl()).dies(),
            Triggers.another(GameObjectFilter.Artifact.nontoken().youControl()).leaves(to = Zone.EXILE)
        )
        val t = target(Targets.Opponent)
        effect = Effects.LoseLife(1, t) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51★"
        artist = "Alex Konstad"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32c7cab2-4fc9-4d53-ba67-902f72799d20.jpg?1783920914"
    }
}
