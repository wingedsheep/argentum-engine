package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CampsiteCuisine = card("Campsite Cuisine") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever this enchantment or a legendary creature you control enters, create a Food token.\n" +
        "Whenever you attack, you may sacrifice X Foods. When you do, up to X target attacking creatures " +
        "each get +3/+3 and gain trample and indestructible until end of turn."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.a(GameObjectFilter.Creature.youControl().legendary()).enters())
        effect = Effects.CreateFood()
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeAnyNumber(GameObjectFilter.Artifact.withSubtype("Food")),
            optional = false
        ) {
            val attackers = targets(
                TargetFilter(GameObjectFilter.Creature.youControl().attacking()),
                dynamicMaxCount = DynamicAmounts.permanentsSacrificedThisWay(), optional = true
            )
            effect = Effects.ForEachTargetOf(attackers,
                Effects.ModifyStats(3, 3, EffectTarget.IterationEntity) then
                    Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity) then
                    Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity)
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "464"
        artist = "Winona Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec6d3402-eed6-44be-a572-9ec0678af403.jpg?1783904649"
        ruling("2025-10-02", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Instant Ramen (an Artifact – Food from the Magic: The Gathering—FINAL FANTASY main set) to pay the cost of Campsite Cuisine's last ability.")
        ruling("2025-10-02", "A Food token is a colorless Food artifact token with \"{2}, {T}, Sacrifice this token: You gain 3 life.\"")
        ruling("2025-10-02", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to pay the cost of Campsite Cuisine's last ability.")
    }
}
