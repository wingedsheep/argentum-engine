package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GrellPhilosopher = card("Grell Philosopher") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Horror Wizard"
    power = 1
    toughness = 4
    oracleText = "Aberrant Tinkering — When this creature enters and at the beginning of your upkeep, each Horror " +
        "you control gains all activated abilities of target artifact an opponent controls until end of " +
        "turn. You may spend blue mana as though it were mana of any color to activate those abilities."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.beginningOf(Step.UPKEEP))
        val t = target(TargetFilter(GameObjectFilter.Artifact.opponentControls()))
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Horror"))) { horror ->
            Effects.GainAllActivatedAbilitiesOf(t, horror, substituteColor = Color.BLUE)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "616"
        artist = "David Astruga"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95ca0ae3-0529-49b1-aff7-d3a05eae45ba.jpg?1783922538"
        ruling("2022-06-10", "Grell Philosopher causes Horrors to gain only activated abilities. They don't gain keyword abilities (unless those keyword abilities are activated), triggered abilities, or static abilities.")
        ruling("2022-06-10", "Activated abilities contain a colon. They're generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2022-06-10", "The granted abilities effectively use “this permanent” rather than “[that card's name],” so you treat the abilities as if they were printed on the creature that gained the ability. For example, say the artifact was Universal Solvent, which has the ability “{7}, {T}, Sacrifice Universal Solvent: Destroy target permanent.” If Grell Philosopher gained that ability, you'd treat it as though it said “{7}, {T}, Sacrifice Grell Philosopher: Destroy target permanent.”")
    }
}
