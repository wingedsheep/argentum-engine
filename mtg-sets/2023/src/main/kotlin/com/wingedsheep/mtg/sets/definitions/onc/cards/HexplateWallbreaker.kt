package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forMirrodin
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HexplateWallbreaker = card("Hexplate Wallbreaker") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Equipment"
    oracleText = "For Mirrodin! (When this Equipment enters, create a 2/2 red Rebel creature token, then attach " +
        "this to it.)\n" +
        "Equipped creature gets +2/+2.\n" +
        "Whenever equipped creature attacks, if it's the first combat phase of the turn, untap each " +
        "attacking creature. After this phase, there is an additional combat phase.\n" +
        "Equip {3}{R}"

    forMirrodin()

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        interveningIf = Conditions.IsFirstCombatPhaseOfTurn
        effect = Patterns.Group.untapGroup(GroupFilter.AttackingCreatures) then Effects.AddCombatPhase
    }

    equipAbility("{3}{R}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Aaron Miller"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f75e6145-79a4-4400-8e0a-c334e4a780fb.jpg?1783918159"
        ruling("2023-02-04", "There's no main phase between your combat phases, so you'll have no opportunity to cast spells or activate abilities that could only be activated any time you could cast a sorcery. For example, you won't be able to cast another creature or activate Hexplate Wallbreaker's equip ability between combats.")
        ruling("2023-02-04", "If you attack with multiple creatures equipped with Hexplate Wallbreakers in one combat phase (or one creature equipped with multiple Hexplate Wallbreakers), you'll have that many additional combat phases, but your attacking creatures are untapped only during the current combat phase.")
        ruling("2023-02-04", "If the ability causes two Rebel tokens to be created (due to an effect such as that of Mondrak, Glory Dominus), the Equipment becomes attached to only one of them.")
        ruling("2023-02-04", "The Rebel enters the battlefield as a 2/2 creature, then the Equipment becomes attached to it. Abilities that trigger when a creature enters the battlefield see that a 2/2 creature entered the battlefield.")
        ruling("2023-02-04", "If the Rebel is destroyed, the Equipment stays on the battlefield. Similarly, you may pay its equip cost to move it from the Rebel token to another creature you control.")
        ruling("2023-02-04", "Once the equipped creature attacks and the triggered ability resolves, you get an additional combat phase even if the equipped creature doesn't survive the first combat phase.")
        ruling("2023-02-04", "Untapping an attacking creature doesn't remove it from combat.")
    }
}
