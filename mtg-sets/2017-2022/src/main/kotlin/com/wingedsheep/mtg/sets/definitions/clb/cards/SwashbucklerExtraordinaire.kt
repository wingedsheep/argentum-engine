package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SwashbucklerExtraordinaire = card("Swashbuckler Extraordinaire") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon Rogue Warrior"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, create a Treasure token. (It's an artifact with \"{T}, Sacrifice this " +
        "token: Add one mana of any color.\")\n" +
        "Whenever you attack, you may sacrifice one or more Treasures. When you do, up to that many target " +
        "creatures gain double strike until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeAnyNumber(GameObjectFilter.Artifact.withSubtype("Treasure")), optional = true,
            reflexiveEffect = Effects.ForEachTarget(Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.ContextTarget(0))),
            reflexiveTargetRequirements = listOf(TargetObject(filter = TargetFilter.Creature, unlimited = true, dynamicMaxCount = DynamicAmounts.permanentsSacrificedThisWay()))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "198"
        artist = "Durion"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b06604f3-c70c-44d6-b1b9-e915552084e0.jpg?1783922731"
    }
}
