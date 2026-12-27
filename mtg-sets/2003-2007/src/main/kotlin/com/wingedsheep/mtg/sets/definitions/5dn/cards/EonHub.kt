package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.references.Player

val EonHub = card("Eon Hub") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Players skip their upkeep steps."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.UPKEEP_STEP, Player.Each)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Daren Bader"
        flavorText = "Its power source is time itself. It absorbs unused minutes and hours, bringing the end of existence always closer."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5d6b270-b4c9-489d-9322-7c8ddc0ca0ac.jpg?1783944381"
        ruling("2004-12-01", "The upkeep step is skipped entirely. The turn proceeds from untap step to draw step.")
        ruling("2004-12-01", "Upkeep-triggered abilities don't trigger, and \"activate only during your upkeep\" abilities can't be activated.")
        ruling("2004-12-01", "Any triggered abilities that triggered during the untap step will go onto the stack at the start of the draw step.")
    }
}
