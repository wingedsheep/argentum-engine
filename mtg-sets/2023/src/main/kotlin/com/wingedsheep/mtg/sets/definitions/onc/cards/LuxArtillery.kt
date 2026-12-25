package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Keyword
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
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LuxArtillery = card("Lux Artillery") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever you cast an artifact creature spell, it gains sunburst. (It enters with a +1/+1 counter " +
        "on it for each color of mana spent to cast it.)\n" +
        "At the beginning of your end step, if there are thirty or more counters among artifacts and " +
        "creatures you control, this artifact deals 10 damage to each opponent."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.ArtifactCreature)
        effect = Effects.GrantKeywordToSpell(Keyword.SUNBURST)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact or GameObjectFilter.Creature).totalCounters(),
            ComparisonOperator.GTE, 30
        )
        effect = Effects.DealDamage(10, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Jason Kang"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3c9579b-e3e7-4dc7-a775-b7c8d2758f24.jpg?1783918152"
        ruling("2023-02-04", "Lux Artillery's last ability will check if there are thirty or more counters among artifacts and creatures you control as your end step begins. If there aren't, the ability won't trigger at all. If there are, the ability will check again as it tries to resolve. If the number of counters among artifacts and creatures you control has fallen below thirty, the ability won't do anything.")
        ruling("2023-02-04", "If the artifact creature already has sunburst (or if you control multiple copies of Lux Artillery), each instance of sunburst works separately.")
    }
}
