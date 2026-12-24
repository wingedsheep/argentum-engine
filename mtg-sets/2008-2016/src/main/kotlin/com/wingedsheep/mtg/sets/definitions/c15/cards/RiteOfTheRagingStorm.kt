package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RiteOfTheRagingStorm = card("Rite of the Raging Storm") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Creatures named Lightning Rager can't attack you or planeswalkers you control.\n" +
        "At the beginning of each player's upkeep, that player creates a 5/1 red Elemental creature token " +
        "named Lightning Rager. It has trample, haste, and \"At the beginning of the end step, sacrifice " +
        "this token.\""

    staticAbility {
        ability = CantAttackYou(
            GroupFilter(GameObjectFilter.Creature.named("Lightning Rager")),
            coversPlaneswalkers = true,
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            power = 5, toughness = 1,
            name = "Lightning Rager",
            colors = setOf(Color.RED),
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            controller = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            triggeredAbilities = listOf(
                grantedTriggeredAbility {
                    trigger = Triggers.anyPlayer.beginningOf(Step.END)
                    effect = Effects.SacrificeTarget(EffectTarget.Self)
                }
            ),
            imageUri = "https://cards.scryfall.io/normal/front/c/d/cde2b3db-d71b-401f-852c-81c39d585a16.jpg?1783938019",
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d44411e5-4046-422e-bf85-c0883c0f16ab.jpg?1783938110"
        ruling("2015-11-04", "The tokens aren't named Elemental. They are named only Lightning Rager. The rule that says a token's name is its creature types applies only if the tokens aren't given a name by the effect that creates them.")
        ruling("2015-11-04", "If Rite of the Raging Storm leaves the battlefield before attackers are declared, creatures named Lightning Rager can attack you or planeswalkers you control.")
    }
}
