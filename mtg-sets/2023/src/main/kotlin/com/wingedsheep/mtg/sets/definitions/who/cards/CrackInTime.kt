package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrackInTime = card("Crack in Time") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Vanishing 3 (This enchantment enters with three time counters on it. At the beginning of your " +
        "upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "When this enchantment enters and at the beginning of your first main phase, exile target creature " +
        "an opponent controls until this enchantment leaves the battlefield."

    keywordAbility(KeywordAbility.vanishing(3))

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.beginningOf(Step.PRECOMBAT_MAIN))
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Eliz Roxs"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/559e77be-42a2-47cf-a2cf-057b37384cb4.jpg?1783914682"
        ruling("2023-10-13", "If Crack in Time leaves the battlefield before its triggered ability resolves, the target creature won't be exiled.")
    }
}
