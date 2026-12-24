package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KalemnesCaptain = card("Kalemne's Captain") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant Soldier"
    power = 5
    toughness = 5
    oracleText = "Vigilance\n" +
        "{5}{W}{W}: Monstrosity 3. (If this creature isn't monstrous, put three +1/+1 counters on it and " +
        "it becomes monstrous.)\n" +
        "When this creature becomes monstrous, exile all artifacts and enchantments."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Mana("{5}{W}{W}")
        effect = Effects.Monstrosity(3)
    }

    triggeredAbility {
        trigger = Triggers.self.becomesMonstrous()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.ArtifactOrEnchantment),
            Effects.Exile(EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97d652b9-1863-4e52-b11e-c4d79971939c.jpg?1783938117"
        ruling("2015-11-04", "Monstrous isn’t an ability that the creature has. It’s just something true about that creature. If the creature stops being a creature or loses its abilities, it continues to be monstrous.")
        ruling("2015-11-04", "Once a creature becomes monstrous, it can’t become monstrous again. If Kalemne’s Captain is already monstrous, the activated ability won’t do anything.")
        ruling("2015-11-04", "An ability that triggers when a creature becomes monstrous won’t trigger if that creature isn’t on the battlefield when its monstrosity ability resolves.")
    }
}
