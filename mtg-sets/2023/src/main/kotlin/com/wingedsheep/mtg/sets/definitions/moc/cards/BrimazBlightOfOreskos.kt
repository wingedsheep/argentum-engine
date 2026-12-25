package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val BrimazBlightOfOreskos = card("Brimaz, Blight of Oreskos") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Phyrexian Cat"
    power = 3
    toughness = 4
    oracleText = "Whenever you cast a Phyrexian creature or artifact creature spell, incubate X, where X is that " +
        "spell's mana value. (Create an Incubator token with X +1/+1 counters on it and \"{2}: Transform " +
        "this token.\" It transforms into a 0/0 Phyrexian artifact creature.)\n" +
        "At the beginning of each end step, if a Phyrexian died under your control this turn, proliferate."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.withSubtype("Phyrexian") or GameObjectFilter.ArtifactCreature)
        effect = Effects.Incubate(DynamicAmounts.triggeringSpellManaValue())
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Any.withSubtype("Phyrexian"), Player.You), ComparisonOperator.GT, 0)
        effect = Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Uriah Voth"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0d31ae7-8580-402a-a917-3d626a9e1f49.jpg?1783917295"
        ruling("2023-04-14", "If you cast a Phyrexian artifact creature spell, Brimaz's first ability will trigger only once.")
        ruling("2023-04-14", "Brimaz's last ability will check as the end step starts to see if a Phyrexian died under your control this turn. If one did not, the ability won't trigger at all.")
    }
}
